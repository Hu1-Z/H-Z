#version 150

// Image intensifier goggles with one, two or four tubes. Each tube is a round field of view; two tubes sit
// side by side as a binocular view, four add outer tubes out at the screen's sides for a panoramic band.
// Inside the tubes the scene is gained up through a soft saturating response, tinted by the phosphor, and
// carries scintillation noise that is strongest where the scene is darkest; bright sources halo.
//
// Everything outside the tubes is the housing, drawn like the gear overlay frames (the gas mask's): flat
// near-black pixels on the same grid, 180 rows to the screen's height, each a slightly different dark grey,
// with the tube edges stepped on that grid. Just inside each edge a couple of pixel rings shade darker; where
// tubes overlap their views merge into one. The image itself stays clear right out to the edge.

uniform sampler2D DiffuseSampler;
uniform sampler2D NoiseSampler;
// 1x1 target from the scene-brightness pass; b holds frame luma stored as luma^(1/4)
uniform sampler2D BrightnessSampler;
uniform vec2 InSize;
uniform float Time;

uniform float TubeCount;
uniform float TubeRadius;
uniform float TubeSpread;
uniform float OuterSpread;
uniform float OuterSquash;
uniform vec3 Phosphor;
uniform float Gain;
uniform float AutoGain;
uniform float NoiseAmount;
uniform float Halo;
uniform float Distortion;

in vec2 texCoord;

out vec4 fragColor;

const vec3 LUMA = vec3(0.2126, 0.7152, 0.0722);
// The overlay frames' pixel rows to the screen's height
const float ROWS = 180.0;

float aspect() {
    return InSize.x / InSize.y;
}

float hash12(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}

// The tube centre and horizontal squash for tube i, in aspect-corrected screen space (height 1)
vec3 tubeAt(int i) {
    float r = TubeRadius;
    if (TubeCount < 1.5) return vec3(0.0, 0.0, 1.0);
    if (TubeCount < 2.5) return vec3(i == 0 ? -TubeSpread * r : TubeSpread * r, 0.0, 1.0);
    if (i == 0) return vec3(-TubeSpread * r, 0.0, 1.0);
    if (i == 1) return vec3(TubeSpread * r, 0.0, 1.0);
    if (i == 2) return vec3(-OuterSpread * r, 0.0, OuterSquash);
    return vec3(OuterSpread * r, 0.0, OuterSquash);
}

int tubeCount() {
    return TubeCount < 1.5 ? 1 : (TubeCount < 2.5 ? 2 : 4);
}

// How far in from tube i's edge q is, in frame pixels (negative outside it)
float pixelsIn(vec2 q, int i) {
    vec3 t = tubeAt(i);
    vec2 d = q - t.xy;
    d.x /= t.z;
    return (1.0 - length(d) / TubeRadius) * TubeRadius * ROWS;
}

void main() {
    float a = aspect();
    vec2 p = (texCoord - 0.5) * vec2(a, 1.0);
    int count = tubeCount();

    // The housing and the tube edges are worked out once per frame pixel, at its middle
    float cellSize = InSize.y / ROWS;
    vec2 cell = floor(texCoord * InSize / cellSize);
    vec2 q = ((cell + 0.5) * cellSize / InSize - 0.5) * vec2(a, 1.0);

    float inside = -1.0e3;
    float rim = 2.0;
    vec2 nearest = vec2(0.0);
    float outer = 0.0;
    for (int i = 0; i < 4; i++) {
        if (i >= count) break;
        float e = pixelsIn(q, i);
        inside = max(inside, e);
        vec3 t = tubeAt(i);
        vec2 d = p - t.xy;
        d.x /= t.z;
        float dist = length(d) / TubeRadius;
        if (dist < rim) {
            rim = dist;
            nearest = t.xy;
            outer = i >= 2 ? 1.0 : 0.0;
        }
    }
    if (inside < 0.0) {
        // The housing: flat dark pixels, each its own shade, like the frames' black
        float h = hash12(cell + 17.0);
        float grey = h < 0.33 ? 10.0 : (h < 0.66 ? 12.0 : 14.0);
        fragColor = vec4(vec3(grey / 255.0), 1.0);
        return;
    }
    rim = clamp(rim, 0.0, 1.0);

    // A little barrel distortion right at the rim of the tube being looked through
    vec2 fromCentre = p - nearest;
    vec2 warped = nearest + fromCentre * (1.0 - Distortion * rim * rim * rim);
    vec2 uv = warped / vec2(a, 1.0) + 0.5;

    // Sharp across the tube, just a touch soft at its very edge, the outer tubes a little softer
    vec2 texel = 1.0 / InSize;
    float blur = pow(rim, 4.0) * 1.2 + outer * 0.8;
    vec3 color = texture(DiffuseSampler, uv).rgb * 0.6;
    color += texture(DiffuseSampler, uv + vec2(blur, 0.0) * texel).rgb * 0.1;
    color += texture(DiffuseSampler, uv - vec2(blur, 0.0) * texel).rgb * 0.1;
    color += texture(DiffuseSampler, uv + vec2(0.0, blur) * texel).rgb * 0.1;
    color += texture(DiffuseSampler, uv - vec2(0.0, blur) * texel).rgb * 0.1;
    float luma = dot(color, LUMA);

    // Automatic brightness control pulls a dark scene up and a bright one down, within limits
    float metered = pow(texture(BrightnessSampler, vec2(0.5)).b, 4.0);
    float control = mix(1.0, clamp(0.32 / max(metered, 0.015), 0.6, 7.0), AutoGain);
    float amplified = 1.0 - exp(-luma * Gain * control * 3.0);

    // Light sources bloom into a halo larger than the source itself
    float halo = 0.0;
    for (int i = 0; i < 8; i++) {
        float angle = float(i) * 0.7853982;
        vec2 offset = vec2(cos(angle), sin(angle)) * texel * 9.0;
        float tap = dot(texture(DiffuseSampler, uv + offset).rgb, LUMA);
        halo += max(tap - 0.72, 0.0);
    }
    amplified += halo * Halo * 0.35;

    // Scintillation: grain that crawls every frame and swamps the image where little light arrives
    vec2 noiseUv = texCoord * InSize / 512.0 + vec2(fract(Time * 37.13), fract(Time * 91.71));
    float grain = texture(NoiseSampler, noiseUv).r - 0.5;
    float strength = NoiseAmount * (0.15 + pow(1.0 - clamp(amplified, 0.0, 1.0), 2.0));
    amplified = clamp(amplified + grain * strength, 0.0, 1.2);

    // A gentle falloff toward the rim, then the pixel rings just inside the edge
    float vignette = 1.0 - 0.22 * pow(rim, 4.0) - outer * 0.08;
    float ring = inside < 1.0 ? 0.45 : (inside < 2.0 ? 0.72 : (inside < 3.0 ? 0.9 : 1.0));
    float shade = amplified * vignette * ring;

    // Phosphor never quite reaches black, and the brightest whites wash out towards white
    vec3 phosphor = Phosphor * (0.03 + shade);
    phosphor = mix(phosphor, vec3(1.0), clamp(shade - 0.9, 0.0, 1.0) * 0.6);
    fragColor = vec4(phosphor, 1.0);
}
