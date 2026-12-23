#version 150

// The view through the eyepieces of the binoculars or the bussol, drawn over a copy of the frame.
//
// The two lenses are worked out here for every screen pixel rather than read from a texture, so
// their soft rims stay smooth at any resolution. The world is sharp in the middle and goes out of
// focus toward the rims, then darkens into the black of the eyecups.

uniform sampler2D Sampler0; // the frame

uniform vec2 ScreenSize;
uniform vec2 Centre;   // middle of the eyepieces, as a fraction of the screen, from the top left
uniform float Scale;   // height of the eyepiece layout, in screen heights
uniform float Strength;
uniform float Blur;     // blur strength from the client config
uniform float LensOffset; // how far each lens sits from the middle; 0 for a single eyepiece

in vec2 texCoord0;

out vec4 fragColor;

// The layout, in units of its own height: two overlapping lenses side by side.
const float LENS_RADIUS = 0.387;
const float SEAM = 0.031;      // how softly the two lenses run into each other
const float RIM_OUTSIDE = 0.088; // the rim fades from here outside the lens edge...
const float RIM_INSIDE = 0.176;  // ...to here inside it

const int TAPS = 64;
const float GOLDEN_ANGLE = 2.39996323;
// Largest blur radius, as a fraction of the screen height.
const float MAX_RADIUS = 0.025;
// Where the blur starts and where it is full, in half screen heights from the centre.
const float SHARP = 0.35;
const float FULL = 1.25;

float noise(vec2 pixel) {
    return fract(52.9829189 * fract(dot(pixel, vec2(0.06711056, 0.00583715))));
}

// Signed distance into the pair of lenses (positive inside), with a rounded seam between them.
float insideLenses(vec2 q) {
    float a = LENS_RADIUS - length(q - vec2(-LensOffset, 0.0));
    float b = LENS_RADIUS - length(q - vec2(LensOffset, 0.0));
    float m = max(a, b);
    return m + SEAM * log(exp((a - m) / SEAM) + exp((b - m) / SEAM));
}

void main() {
    vec2 uv = gl_FragCoord.xy / ScreenSize;
    vec2 topDown = vec2(uv.x, 1.0 - uv.y);
    vec2 fromCentre = (topDown - Centre) * vec2(ScreenSize.x / ScreenSize.y, 1.0);
    float grain = noise(gl_FragCoord.xy);

    // How dark the eyecups are here: 0 in the clear lens, 1 in the black.
    float t = clamp((insideLenses(fromCentre / Scale) + RIM_OUTSIDE) / (RIM_OUTSIDE + RIM_INSIDE), 0.0, 1.0);
    t = t * t * (3.0 - 2.0 * t);
    float dark = pow(1.0 - t, 2.2);

    // Out of focus away from the middle, and fully so where the eyecups darken.
    float radial = smoothstep(SHARP, FULL, length(fromCentre * 2.0));
    float amount = max(radial, smoothstep(0.0, 0.6, dark));
    float radius = amount * amount * Strength * Blur * ScreenSize.y * MAX_RADIUS;
    vec3 colour = texture(Sampler0, uv).rgb;

    if (radius > 0.5) {
        // A golden angle spiral fills the disc evenly; turning it per pixel trades the pattern of
        // the taps for fine grain, which the eye does not notice.
        float turn = 6.2831853 * grain;
        vec3 sum = colour;
        for (int i = 1; i < TAPS; i++) {
            float r = sqrt(float(i) / float(TAPS)) * radius;
            float a = float(i) * GOLDEN_ANGLE + turn;
            sum += texture(Sampler0, uv + vec2(cos(a), sin(a)) * r / ScreenSize).rgb;
        }
        colour = sum / float(TAPS);
    }

    // A little grain on the darkening too, so the long gradient never shows bands.
    dark = clamp(dark + (grain - 0.5) / 255.0, 0.0, 1.0);
    colour *= 1.0 - dark * Strength;

    fragColor = vec4(colour, 1.0);
}
