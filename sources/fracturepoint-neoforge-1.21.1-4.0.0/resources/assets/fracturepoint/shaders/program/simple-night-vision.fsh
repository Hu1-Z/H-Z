#version 150
// Simple (analogue tube) night vision.
//
// Night vision from 4rknova, adjusted for my purposes.
//
// Was a single circle pushed to the right of the screen with the raw, un-intensified
// scene still visible around it. Now the intensified image covers the whole frame and
// the mask is four overlapping tubes in a row, centred - a GPNVG-18 style quad array.
//
// Also moved from #version 120 to 150: the old file declared `varying`/gl_FragColor
// against vanilla's #version 150 blit.vsh, which only links on lenient drivers.

in vec2 texCoord;
in vec2 oneTexel;

out vec4 fragColor;

uniform sampler2D DiffuseSampler;
uniform sampler2D NoiseSampler;
uniform float Time;
uniform vec2 InSize;
uniform float CenterOffsetX;   // nudges the whole tube cluster sideways; 0 = centred

const vec3 LUM = vec3(0.2126, 0.7152, 0.0722);
const vec3 TUBE_GREEN = vec3(0.2, 1.0, 0.2);

// Spacing is well under 2*radius, so neighbouring tubes overlap and the union reads
// as one wide panoramic field with the scalloped edge the real optic has.
const float TUBE_RADIUS  = 0.82;
const float TUBE_SPACING = 0.70;

float hash(in float n) { return fract(sin(n) * 43758.5453123); }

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
    vec2 p = texCoord;

    vec3 scene = texture(DiffuseSampler, p).rgb;

    vec3 nv = scene;
    nv += sin(hash(Time)) * 0.01;
    nv += hash((hash(p.x) + p.y) * Time) * 0.1;

    float gray = dot(nv, LUM);
    vec3 nightVision = TUBE_GREEN * gray * 2.5;

    // aspect-corrected screen space: y in [-1,1], x scaled by the aspect ratio
    vec2 n = (p * 2.0 - 1.0) * vec2(InSize.x / max(InSize.y, 1.0), 1.0);

    // one pass over the four tubes, collecting both the union mask and the distance
    // to the nearest tube centre (used for the per-tube falloff)
    // The tube edges are found once per frame pixel, at its middle, so they step like the frames' edges
    vec2 cell = frameCell(p);
    vec2 c = (cellCentre(cell) * 2.0 - 1.0) * vec2(InSize.x / max(InSize.y, 1.0), 1.0);
    bool inside = false;
    float nearest = 1e9;
    for (int i = 0; i < 4; i++) {
        float offset = (float(i) - 1.5) * TUBE_SPACING + CenterOffsetX;
        nearest = min(nearest, length(n - vec2(offset, 0.0)));
        if (length(c - vec2(offset, 0.0)) < TUBE_RADIUS) inside = true;
    }
    if (!inside) {
        fragColor = vec4(housing(cell), 1.0);
        return;
    }

    // real tubes dim toward their own rim rather than staying flat to the edge
    float falloff = 1.0 - 0.3 * smoothstep(0.25, TUBE_RADIUS, nearest);

    fragColor = vec4(nightVision * falloff, 1.0);
}
