#version 150

uniform float NightVisionEnabled;
uniform float VignetteEnabled;
uniform float VignetteRadius;
uniform float Brightness;
uniform float SepiaRatio;
uniform sampler2D DiffuseSampler;
uniform sampler2D NoiseSampler;
uniform float Time;
uniform vec2 InSize;
uniform float NoiseAmplification;
uniform float IntensityAdjust;
uniform float RedValue;
uniform float GreenValue;
uniform float BlueValue;

in vec2 texCoord;
in vec2 oneTexel;
in vec4 outPos;

out vec4 fragColor;

const float SOFTNESS = 0.25;
const float contrast = 0.8;
const vec3 SEPIA = vec3(1.2, 1.0, 0.8);

// The housing around the view, drawn like the gear overlay frames (the gas mask's): flat near-black pixels
// on the frames' grid, 180 rows to the screen's height, each one of the same three dark greys
const float ROWS = 180.0;

vec2 frameCell(vec2 uv) {
    return floor(uv * InSize / (InSize.y / ROWS));
}

vec2 cellCentre(vec2 cell) {
    return (cell + 0.5) * (InSize.y / ROWS) / InSize;
}

vec3 housing(vec2 cell) {
    vec3 p3 = fract(vec3((cell + 17.0).xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    float h = fract((p3.x + p3.y) * p3.z);
    return vec3(h < 0.33 ? 10.0 : (h < 0.66 ? 12.0 : 14.0)) / 255.0;
}

void main() {
    vec4 texColor = texture(DiffuseSampler, texCoord.xy);

    // Gamma correction to lift shadows
    texColor.rgb = pow(texColor.rgb, vec3(0.5)) * Brightness;

    if (NightVisionEnabled > 0) {
        // Calculate scene brightness
        float sceneBrightness = dot(texColor.rgb, vec3(0.299, 0.587, 0.114));

        // Simulate overexposure in bright areas
        float overexposure = smoothstep(0.6, 0.9, sceneBrightness);
        texColor.rgb = mix(texColor.rgb, vec3(1.0), overexposure * 0.8);

        // More noise in dark areas, less in bright
        float noiseIntensity = pow(1.0 - sceneBrightness, 2.0) * NoiseAmplification;

        vec2 uv;
        uv.x = sin(Time * 50.0) * 0.5;
        uv.y = cos(Time * 73.0) * 0.5;
        vec3 noise = texture(NoiseSampler, texCoord.xy + uv).rgb * noiseIntensity;  // ← Use noiseIntensity here!
        texColor.rgb += noise.rgb * 0.10;  // ← Apply to all RGB channels

        // Add bloom/glow around bright light sources
        if (sceneBrightness > 0.8) {
            texColor.rgb += vec3(0.3) * (sceneBrightness - 0.8) * 5.0;
        }
    }

    if (VignetteEnabled > 0) {
        // Stepped on the frame grid, the view ends where the vignette would have gone dark; inside it the
        // image only dims a little toward that edge
        vec2 cell = frameCell(texCoord.xy);
        if (distance(cellCentre(cell), vec2(0.5)) > VignetteRadius - SOFTNESS * 0.3) {
            fragColor = vec4(housing(cell), 1.0);
            return;
        }
        float dist = distance(texCoord.xy, vec2(0.5, 0.5));
        float vignette = mix(0.6, 1.0, smoothstep(VignetteRadius, VignetteRadius - SOFTNESS, dist));
        texColor.rgb *= vignette;
        texColor.a = 1.0;
    }

    if (NightVisionEnabled > 0) {
        vec2 center = vec2(0.5, 0.5);
        vec2 scaledCoord = (texCoord.xy - center) * vec2(InSize.x / InSize.y, 1.0);
        float dist = length(scaledCoord);

        if (dist <= 2.0) {
            const vec3 lumvec = vec3(0.30, 0.59, 0.11);
            float intensity = dot(lumvec, texColor.rgb);
            intensity = clamp(contrast * (intensity - 0.5) + 0.5, 0.0, 1.0);
            float color = clamp(intensity / 0.59, 0.0, 1.0) * IntensityAdjust;
            vec4 visionColor = vec4(RedValue * color, GreenValue * color, BlueValue * color, 1.0);
            float gray = dot(texColor.rgb, vec3(0.299, 0.587, 0.114));
            vec4 grayColor = vec4(gray, gray, gray, 1.0);
            texColor = grayColor * visionColor;
        }
    }

    if (SepiaRatio > 0) {
        float gray = dot(texColor.rgb, vec3(0.299, 0.587, 0.114));
        vec4 sepiaColor = vec4(vec3(gray) * SEPIA, 1.0);
        texColor = mix(texColor, sepiaColor, SepiaRatio);
    }

    fragColor = vec4(texColor.rgb, 1.0);
}