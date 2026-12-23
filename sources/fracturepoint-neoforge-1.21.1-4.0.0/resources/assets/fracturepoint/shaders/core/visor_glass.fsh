#version 150

// The view through a mask's lenses or a helmet's visor. The overlay texture is the frame (alpha 1, flat
// dark) and the glass is everything it leaves clear. Frameless glass (a gas mask, Metro style: no frame
// drawn at all) has no texture and takes the screen's own edges as its rim.
//
// The glass is optic glass (after the PiP scope glass): the image bends and softens toward the rim, the
// colours split slightly there, less light gets through at a glancing angle, and the surface catches a
// faint coated sheen and soft window highlights that drift as the head moves, over smudges and specks of
// dust. It never mirrors the world itself: no reflected scene and no flare ghosts of lights in view.
//
// A gas mask (frameless) catches no reflections; instead its own edge shows, dark and out of focus, and its
// grime gathers round the edge of the lens, lit up by bright light behind it.
//
// On top of that is what the weather leaves on it, Metro style: rain as fine condensation beading the glass
// with streams running down through it (never across the middle of the view), snowflakes that land as small
// white blobs and melt in seconds, a sheet of water draining off after a swim, blood splatter (coloured as
// the creature's blood when Cruor is there), and the wearer's own breath fogging the inside on every exhale
// (worse in the cold and as the filter runs out). The wearer's own left hand (drawn as the first-person arm,
// not here) wipes the outside clear, coming up at the left and sliding straight across: the old layer stays
// on the glass ahead of the hand, a new one starts behind it, condensation is left as wet streaks and blood
// is dragged into smears. Dust in dry country and soot from fires build up there too
// (soot only smears when wiped), and in the cold, frost feathers in from the rim, melting back into beads.
// And as the gear wears out the glass cracks where it was hit: hairline cracks, Metro style, or chunky ones on
// the frames' pixel grid. Worn right through, it is gone but for a jagged ring left in the rim.
//
// The cracks cost far more than the rest, so they are worked out only when they change, into a cache of two
// targets (CrackPass.x 1 and 2), and read back from it each frame.
//
// Each part can instead be drawn pixel style, Minecraft style (a bit each in Style.x): worked out once per
// pixel of the overlay frames' grid (180 rows to the screen's height), shaded flat in a few steps and without
// blur. Blocky rain bends the view in whole pixels and is shaded like the game's water, a darker pixel rim low
// on the right and a faint light blue pixel up on the left. Parts switched off arrive with nothing to draw,
// and the lens's own optics go with Style.y.

uniform sampler2D Sampler0;  // the frame drawn so far, mipmapped
uniform sampler2D Sampler1;  // the overlay texture
uniform sampler2D Sampler2;  // distance into the window from the frame's edge: 1 at 64 overlay texels or more

uniform vec2 ScreenSize;  // framebuffer pixels
uniform vec4 Glass;       // x: wear, 0 intact to 1 shattered; y: frame opacity, 0 for frameless; z: pattern seed;
                          // w: 1 for glass
uniform vec4 Tint;        // rgb: glass colour; a: strength
uniform vec4 Optics;      // x: reflections; y: dirt; zw: reflection drift with the head, in screen heights
uniform vec4 WetOld;      // the layer on the glass ahead of the hand (all of it when not wiping):
                          // x: rain beads; y: snow; z: water sheet; w: bead pattern seed
uniform vec4 WetNew;      // the layer building up behind the hand while it wipes
uniform vec4 Wipe;        // x: sweep, 0 to 1; y: smear left behind; z: 1 while wiping; w: running drops
uniform vec4 Breath;      // x: exhale, 0 to 1; y: fog from a spent filter; z: cold; w: seconds, wrapped
uniform vec4 Style;       // x: the parts drawn pixel style, a bit each (PX_ below); y: 1 with the lens's optics on
uniform vec4 Splat0;      // blood: xy centre, z radius (screen heights), w amount; negative once the hand has
uniform vec4 Splat1;      // smeared it
uniform vec4 Splat2;
uniform vec4 Splat3;
uniform vec4 Splat4;
uniform vec4 Splat5;
uniform vec4 SplatTint0;  // each splat's colour, rgb
uniform vec4 SplatTint1;
uniform vec4 SplatTint2;
uniform vec4 SplatTint3;
uniform vec4 SplatTint4;
uniform vec4 SplatTint5;
uniform sampler2D Sampler3;  // the crack cache: line, glint, shade, halo
uniform sampler2D Sampler4;  // and crushed glass, the pieces' light, push (signed values round 128)
uniform vec4 CrackPass;   // x: 0 to draw the glass, 1 or 2 to work the cracks out into the cache's first or second
                          // target; y: 1 when the cache holds cracks to read; z: 1 once the glass is broken out
uniform vec4 Crack0;      // each impact: xy where on the lens (-1 to 1, y up), z the wear it starts at, w its seed
uniform vec4 Crack1;
uniform vec4 Crack2;
uniform vec4 Crack3;
uniform vec4 Crack4;
uniform vec4 GrimeOld;    // the layer ahead of the hand: x unused, y dust, z soot, w frost
uniform vec4 GrimeNew;    // the layer behind it while it wipes
uniform vec4 Residue;     // what wiping leaves: x soot streaked across, y unused; zw the same from before
                          // the wipe, still there ahead of the hand

in vec2 texCoord;

out vec4 fragColor;

const float TAU = 6.2831853;
const int IMPACTS = 5;
const int SPOKES = 8;

// The wipe: the hand comes up at the left and slides straight across to past the right edge. The
// first-person wipe clip (nvg_hand's animation.wipe) moves the same way, so keep the two together.
const float WIPE_OVERSHOOT = 0.15;

// Hashes without sine, the same on every driver.
float hash12(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}

vec2 hash22(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * vec3(0.1031, 0.1030, 0.0973));
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.xx + p3.yz) * p3.zy);
}

float valueNoise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash12(i), hash12(i + vec2(1.0, 0.0)), u.x),
               mix(hash12(i + vec2(0.0, 1.0)), hash12(i + vec2(1.0, 1.0)), u.x), u.y);
}

float luma(vec3 c) {
    return dot(c, vec3(0.2126, 0.7152, 0.0722));
}

vec2 dirOf(float angle) {
    return vec2(cos(angle), sin(angle));
}

float aspect;

// Blocky rain: one pixel of the overlay frames, in screen space, and a point snapped to the middle of its pixel
bool blocky;
const float GRID = 2.0 / 180.0;

vec2 snapped(vec2 p) {
    return (floor(p / GRID) + 0.5) * GRID;
}

// The parts drawn pixel style: bit i of Style.x is part i of FPConfig.GlassPart, so keep the two in step
const int PX_LENS = 1;
const int PX_REFLECTIONS = 2;
const int PX_SMUDGES = 4;
const int PX_RAIN = 8;
const int PX_SNOW = 16;
const int PX_WATER = 32;
const int PX_BREATH = 64;
const int PX_BLOOD = 128;
const int PX_DUST = 256;
const int PX_SOOT = 512;
const int PX_FROST = 1024;
const int PX_CRACKS = 2048;
int pixelParts;

bool pixelStyle(int part) {
    return (pixelParts & part) != 0;
}

// Pixel style shades flat: an amount in a few steps
float stepped(float v) {
    return floor(v * 3.0 + 0.35) / 3.0;
}

bool pixelSnow;
bool pixelSheet;
bool frameless;

// Screen space (x across, y from -1 at the bottom to 1 at the top) to texture coordinates.
vec2 toUv(vec2 p) {
    return p / vec2(aspect, 1.0) * 0.5 + 0.5;
}

vec3 scene(vec2 uv, float lod) {
    return textureLod(Sampler0, clamp(uv, vec2(0.001), vec2(0.999)), lod).rgb;
}

// Distance in from the frame at a point, in screen heights (see main); frameless glass is bounded by the screen
float rimAt(vec2 p) {
    vec2 u = toUv(p);
    return frameless
            ? 2.0 * min(min(u.x, 1.0 - u.x) * aspect, min(u.y, 1.0 - u.y))
            : texture(Sampler2, vec2(u.x, 1.0 - u.y)).r * 0.711;
}

// How far in from the edge of the lens itself at a point (see main)
float lensEdgeAt(vec2 p) {
    vec2 lensM = p / vec2(aspect, 1.0) * vec2(0.97, 1.0) + vec2(0.0, 0.06);
    float lensE = length(lensM * vec2(1.0, lensM.y < 0.0 ? 1.1 : 0.96));
    float rim = rimAt(p);
    return frameless ? min(rim, max(0.0, 1.25 - lensE) * 0.8) : rim;
}

// ---- Cracks ----------------------------------------------------------------------------------------
// Crack lines, the refraction beside them and the crushed glass at impact centres, gathered over every
// impact.
float px;         // one crack cell in screen space
float lineWidth;  // a crack's width at its root
float line;       // how much of this pixel is a crack line
float halo;       // how close it is to one
float frost;      // how crushed the glass is here
vec2 push;        // where the glass beside a crack bends the image, in pixels

void segment(vec2 p, vec2 a, vec2 b, float from, float to, float strength) {
    vec2 ab = b - a;
    float t = clamp(dot(p - a, ab) / max(dot(ab, ab), 1.0e-8), 0.0, 1.0);
    vec2 closest = a + ab * t;
    vec2 away = p - closest;
    float dist = length(away);
    // Thinner toward the tip, and fading out over its last stretch, as a crack runs out.
    float along = mix(from, to, t);
    float width = lineWidth * mix(1.5, 0.45, along);
    float fade = 1.0 - smoothstep(0.75, 1.0, along) * 0.7;
    line = max(line, (1.0 - smoothstep(width * 0.5, width * 0.5 + px, dist)) * fade * strength);
    float near = 1.0 - smoothstep(0.0, px * 2.5, dist);
    halo = max(halo, near * fade * strength);
    if (dist > 1.0e-6) push += away / dist * near * (1.0 - near) * 4.0 * strength;
}

float spokeAngle(float k, float seed) {
    return (k + 0.5 + (hash12(vec2(k, seed)) - 0.5) * 0.7) / float(SPOKES) * TAU;
}

void spoke(vec2 p, vec2 centre, float k, float reach, float seed, float grow) {
    vec2 h = hash22(vec2(k + 3.0, seed));
    vec2 bends = hash22(vec2(k + 41.0, seed * 1.37)) - 0.5;
    // Some spokes run the full reach, others stop short; the short ones only start once the impact
    // has grown a little.
    float size = reach * mix(0.35, 1.0, h.y) * clamp(grow * 2.0 - h.x * 0.6, 0.0, 1.0);
    if (size <= 0.0) return;
    float theta = spokeAngle(k, seed);
    vec2 p1 = centre + dirOf(theta + bends.x * 0.35) * size * 0.34;
    vec2 p2 = p1 + dirOf(theta + bends.y * 0.5) * size * 0.33;
    vec2 p3 = p2 + dirOf(theta + (h.x - 0.5) * 0.6) * size * 0.33;
    segment(p, centre, p1, 0.0, 0.34, 1.0);
    segment(p, p1, p2, 0.34, 0.67, 1.0);
    segment(p, p2, p3, 0.67, 1.0, 1.0);
    // A fork off the middle of every other spoke.
    if (h.x > 0.45) {
        float side = h.y > 0.5 ? 1.0 : -1.0;
        vec2 fork = p2 + dirOf(theta + side * (0.45 + 0.4 * h.x)) * size * 0.3;
        segment(p, p2, fork, 0.55, 1.0, 0.8);
    }
}

void impact(vec2 p, vec2 centre, float grow, float seed) {
    float reach = mix(0.16, 0.95, grow);
    vec2 d = p - centre;
    float r = length(d);
    if (r > reach * 1.25) return;

    // Only the spokes either side of this pixel's direction can reach it.
    float sector = floor(atan(d.y, d.x) / TAU * float(SPOKES));
    for (int j = -1; j <= 1; j++) {
        spoke(p, centre, mod(sector + float(j), float(SPOKES)), reach, seed, grow);
    }

    // Ring fractures: straight runs between neighbouring spokes, at two radii, not between every pair.
    if (grow > 0.3) {
        for (int m = 0; m < 2; m++) {
            float radius = reach * (0.14 + 0.2 * float(m));
            if (abs(r - radius) > reach * 0.12) continue;
            for (int j = -1; j <= 0; j++) {
                float k = mod(sector + float(j), float(SPOKES));
                float k2 = mod(k + 1.0, float(SPOKES));
                vec2 h = hash22(vec2(k * 3.0 + float(m), seed + 5.0));
                if (h.x < 0.4) continue;
                float wobble = 1.0 + (h.y - 0.5) * 0.3;
                vec2 a = centre + dirOf(spokeAngle(k, seed)) * radius * wobble;
                vec2 b = centre + dirOf(spokeAngle(k2, seed)) * radius * (2.0 - wobble);
                segment(p, a, b, 0.5, 0.85, smoothstep(0.3, 0.6, grow) * 0.85);
            }
        }
    }

    // The crushed centre: a small frosted spot that spreads as the impact grows.
    float core = reach * 0.06 + px * 2.0;
    frost = max(frost, (1.0 - smoothstep(core * 0.4, core, r)) * smoothstep(0.0, 0.4, grow));
}

// ---- Realistic cracks (not PX_CRACKS) ----------------------------------------------------------------
// Metro style, what a round leaves in a mask's lens: a small crushed spot of milky glass, and bursting out of
// it a dense spray of bright hairline cracks. They run out at uneven angles, bunching here and gaping there;
// most stop a little way out, a few run on across the glass, kinking as they go, and the long ones split.
// Close in, a few short cracks run across between them. Each crack is a fracture face standing in the glass:
// it catches the light as a bright thread, throws a thin shadow on its far side, and the view right beside it
// bends. Close in, the pieces between them no longer lie quite flat, so each shifts the view behind it a
// little and catches the light a little differently. All of it is worked out into the crack cache only when
// the cracks change, so it can afford to be thorough.
const int R_SPIKES = 36;  // cracks bursting out of an impact, one to each slice of the circle round it
const int R_KINKS = 5;    // straight runs along a crack
const vec2 LIGHT = vec2(-0.6, 0.8);

float glint;      // how squarely the crack line here faces the light
float shade;      // the shadow beside a crack
vec2 shardShift;  // where the piece of glass here moves the view, in pixels
float shardLight; // how much brighter or darker the piece here catches the light

// Crack k's direction: anywhere within its slice, so they bunch and gape unevenly
float rAngle(float k, float seed) {
    return (k + 0.1 + 0.8 * hash12(vec2(k, seed + 0.7))) / float(R_SPIKES) * TAU;
}

// How far crack k runs, as a share of the impact's reach: most stop short, about one in six runs on
float rLength(float k, float seed) {
    vec2 h = hash22(vec2(k + 11.0, seed));
    if (h.x < 0.17) return mix(0.65, 1.0, h.y);
    if (h.x < 0.45) return mix(0.2, 0.45, h.y);
    return mix(0.04, 0.18, h.y * h.y);
}

// How much of it has run out yet: the short ones first, the long ones as the impact grows
float rGrown(float k, float seed, float grow) {
    float h = hash12(vec2(k + 29.0, seed));
    return rLength(k, seed) > 0.6
            ? smoothstep(0.1 + h * 0.15, 0.85, grow)
            : clamp(grow * 2.5 - h * 0.6, 0.0, 1.0);
}

// Vertex i along crack k, length len: each straight run turns a little, never far off its line
vec2 rVertex(vec2 centre, float k, float i, float len, float seed) {
    float angle = rAngle(k, seed);
    float drift = 0.0;
    for (int m = 1; m <= R_KINKS; m++) {
        if (float(m) > i) break;
        drift = clamp(drift + (hash12(vec2(k * 13.0 + float(m), seed + 5.0)) - 0.5) * 0.22, -0.13, 0.13);
    }
    float along = len * (i / float(R_KINKS)) * (i > 0.0 && i < float(R_KINKS)
            ? 1.0 + (hash12(vec2(k * 7.0 + i, seed + 3.0)) - 0.5) * 0.3 : 1.0);
    return centre + dirOf(angle + drift) * along;
}

void rSegment(vec2 p, vec2 a, vec2 b, float from, float to, float strength) {
    vec2 ab = b - a;
    float len2 = dot(ab, ab);
    if (len2 < 1.0e-12) return;
    float t = clamp(dot(p - a, ab) / len2, 0.0, 1.0);
    vec2 away = p - (a + ab * t);
    float dist = length(away);
    if (dist > px * 7.0) return;
    // Wider at its root, drawn out to a thread at the tip, and fading over its last stretch as it runs out
    float along = mix(from, to, t);
    float width = lineWidth * mix(2.6, 0.2, pow(along, 0.6));
    float drawn = max(width, px);
    float s = (1.0 - smoothstep(0.55, 1.0, along) * 0.85) * strength * clamp(width / px, 0.2, 1.0);
    float core = (1.0 - smoothstep(drawn * 0.5 - px * 0.5, drawn * 0.5 + px * 0.6, dist)) * s;
    if (core > line) {
        line = core;
        // The face glints as it turns to the light, and here and there a chip of it flares
        float facing = abs(dot(vec2(-ab.y, ab.x) / sqrt(len2), LIGHT));
        float chip = step(0.93, hash12(floor(vec2(along * 40.0, from * 97.0 + to * 13.0))));
        glint = clamp(0.35 + 0.65 * facing + chip * 0.5, 0.0, 1.0);
    }
    if (dot(away, LIGHT) < 0.0) shade = max(shade, (1.0 - smoothstep(drawn * 0.5, drawn * 0.5 + px * 1.6, dist)) * s);
    float near = 1.0 - smoothstep(0.0, px * 5.0, dist);
    halo = max(halo, near * s * 0.8);
    if (dist > 1.0e-7) push += away / dist * near * (1.0 - near) * 3.0 * s;
}

// Crack k, where it passes near p (r from the centre); long ones split, once or twice
void rSpike(vec2 p, float r, vec2 centre, float k, float reach, float seed, float grow) {
    float len = rLength(k, seed) * reach;
    float shown = rGrown(k, seed, grow);
    float margin = px * 7.0;
    if (shown <= 0.0 || r > len * shown * 1.18 + margin) return;
    float strength = rLength(k, seed) > 0.6 ? 1.0 : mix(0.75, 1.0, hash12(vec2(k + 47.0, seed)));
    vec2 prev = centre;
    float reached = shown * float(R_KINKS);
    for (int m = 1; m <= R_KINKS; m++) {
        float i = float(m);
        float cut = clamp(reached - (i - 1.0), 0.0, 1.0);
        if (cut <= 0.0) break;
        vec2 cur = rVertex(centre, k, i, len, seed);
        rSegment(p, prev, mix(prev, cur, cut), (i - 1.0) / float(R_KINKS), (i - 1.0 + cut) / float(R_KINKS), strength);
        // A split off the second and fourth vertices of the longer cracks
        if (cut >= 1.0 && (m == 2 || m == 4) && len > reach * 0.2) {
            vec2 hf = hash22(vec2(k * 5.0 + i, seed + 21.0));
            if (hf.x < (m == 2 ? 0.7 : 0.45)) {
                float branch = (len - length(cur - centre)) * mix(0.3, 0.65, hf.y) * clamp(reached - i, 0.0, 1.0);
                if (branch > 0.0 && length(p - cur) < branch * 1.1 + margin) {
                    float side = hash12(vec2(k * 3.0 + i, seed + 23.0)) > 0.5 ? 1.0 : -1.0;
                    vec2 dir = normalize(cur - prev);
                    float turn = side * mix(0.25, 0.6, hf.x / 0.7);
                    vec2 b1 = cur + dirOf(atan(dir.y, dir.x) + turn) * branch * 0.5;
                    vec2 b2 = b1 + dirOf(atan(dir.y, dir.x) + turn * 0.6 + (hf.y - 0.5) * 0.3) * branch * 0.5;
                    rSegment(p, cur, b1, 0.4, 0.7, strength * 0.85);
                    rSegment(p, b1, b2, 0.7, 1.0, strength * 0.85);
                }
            }
        }
        prev = cur;
    }
}

// Where crack k crosses distance rc from the centre (rc inside its first runs)
vec2 rAt(vec2 centre, float k, float rc, float reach, float seed) {
    float len = rLength(k, seed) * reach;
    vec2 prev = centre;
    float rPrev = 0.0;
    for (int m = 1; m <= R_KINKS; m++) {
        vec2 cur = rVertex(centre, k, float(m), len, seed);
        float rc2 = length(cur - centre);
        if (rc2 >= rc) return mix(prev, cur, (rc - rPrev) / max(rc2 - rPrev, 1.0e-6));
        prev = cur;
        rPrev = rc2;
    }
    return prev;
}

void rImpact(vec2 p, vec2 centre, float grow, float seed) {
    float reach = mix(0.14, 0.75, grow);
    vec2 d = p - centre;
    float r = length(d);
    if (r > reach * 1.25) return;
    float theta = atan(d.y, d.x);
    if (theta < 0.0) theta += TAU;
    float slice = TAU / float(R_SPIKES);
    float s = floor(theta / slice);

    // Only the cracks starting a few slices either way can come near p; right by the centre, any can
    if (r < px * 12.0 + reach * 0.03) {
        for (int k = 0; k < R_SPIKES; k++) rSpike(p, r, centre, float(k), reach, seed, grow);
    } else {
        for (int j = -3; j <= 3; j++) rSpike(p, r, centre, mod(s + float(j), float(R_SPIKES)), reach, seed, grow);
    }

    // Short cracks across between neighbours, close in: jagged, bowed a little outward
    if (r < reach * 0.42) {
        for (int j = -2; j <= 1; j++) {
            float k = mod(s + float(j), float(R_SPIKES));
            float k2 = mod(k + 1.0, float(R_SPIKES));
            vec2 h = hash22(vec2(k * 3.0, seed + 41.0));
            if (h.x > 0.42) continue;
            float rc = reach * mix(0.04, 0.3, h.y);
            float need = smoothstep(0.15, 0.45, grow);
            if (need <= 0.0 || rLength(k, seed) * reach * rGrown(k, seed, grow) < rc
                    || rLength(k2, seed) * reach * rGrown(k2, seed, grow) < rc) continue;
            vec2 a = rAt(centre, k, rc, reach, seed);
            vec2 b = rAt(centre, k2, rc * mix(0.8, 1.25, hash12(vec2(k, seed + 43.0))), reach, seed);
            vec2 mid = mix(a, b, 0.45 + 0.1 * h.x);
            mid += normalize(mid - centre + 1.0e-6) * length(b - a) * (hash12(vec2(k, seed + 45.0)) - 0.3) * 0.35;
            rSegment(p, a, mid, 0.45, 0.75, need * 0.8);
            rSegment(p, mid, b, 0.45, 0.75, need * 0.8);
        }
    }

    // Close in, the pieces between the cracks are loose: each shifts the view and catches the light its own way
    float piece = theta < rAngle(s, seed) ? s - 1.0 : s;
    float band = floor(r / (reach * 0.12));
    float loose = smoothstep(0.1, 0.5, grow) * (1.0 - smoothstep(reach * 0.06, reach * 0.22, r));
    vec2 hp = hash22(vec2(mod(piece, float(R_SPIKES)) * 3.1 + band * 17.0, seed + 31.0));
    shardShift += (hp - 0.5) * 2.0 * loose;
    shardLight += (hash12(vec2(mod(piece, float(R_SPIKES)) * 5.7 + band, seed + 37.0)) - 0.5) * 0.05 * loose;

    // The crushed centre: a small spot of milky, powdered glass, packed with fine fractures and glowing a
    // little where the light scatters through it
    float shown = smoothstep(0.0, 0.25, grow);
    float core = reach * 0.03 + px * 3.0;
    frost = max(frost, (1.0 - smoothstep(core * 0.35, core, r)) * shown);
    halo = max(halo, exp(-r / (reach * 0.018 + px * 2.0)) * 0.9 * shown);
    float fineReach = reach * 0.1 + px * 5.0;
    if (r < fineReach && r > 1.0e-6) {
        vec2 outward = d / r;
        float fibres = smoothstep(0.72, 0.92, valueNoise(outward * 34.0 + seed + r / reach * 4.0));
        float fine = fibres * (1.0 - smoothstep(fineReach * 0.25, fineReach, r)) * shown;
        if (fine * 0.8 > line) {
            line = fine * 0.8;
            glint = 0.8;
        }
    }
}

float ridge(float n) {
    return 1.0 - abs(n * 2.0 - 1.0);
}

// ---- Weather -----------------------------------------------------------------------------------------
// What a layer of weather does to one pixel of glass.
vec2 bend;      // where water bends the image, in screen space
float wetBlur;  // extra blur, in mip levels
float beadHit;  // how much of the pixel is a bead or a drop, for its rim and highlight
vec2 beadNormal;
float snowCover;  // snowflakes
float pixelWater; // how much of the pixel is blocky rain
float beadPixel;  // one grid pixel across the bead being looked through, in its radii
float waterOn;    // how much liquid water sits on this pixel: beads, streams, a sheet (blood runs into it)

// ---- Rain ----
// Rain never sits on the glass as a drop, Metro style. As the glass gets wet it beads all over with fine
// condensation, drops too small to run, and streams run down through it: a heavier drop sliding down a
// wandering path in fits and starts, pulling a wet trail that dries off behind it and wiping the
// condensation off where it went. Streams keep out of the middle of the view. Heights are in screen units;
// the view is bent by the slope of the streams' height field (worked out from three samples).

float streamWet;  // how much a stream has just run over this pixel, which clears the condensation there
float mist;       // how much condensation scatters the view here

// One stream at a time down each column of the glass. It starts near the top, runs off the bottom and its
// trail dries, and the next one in that column comes a few seconds later. record: whether this sample sets
// streamWet (the slope samples beside it do not).
float stream(vec2 p, float cols, float amount, float time, float seed, bool record) {
    float width = 2.0 * aspect / cols;
    float column = floor((p.x + aspect) / width);
    vec2 hc = hash22(vec2(column, seed + 3.0));
    float period = mix(3.5, 6.5, hc.x);
    float cycle = time / period + hc.y * 13.0;
    float k = floor(cycle);
    float phase = fract(cycle);
    vec2 hk = hash22(vec2(column * 1.31 + k, seed + 7.0));
    if (hk.x > amount) return 0.0;
    float start = mix(0.55, 1.15, hk.y);
    // The head is off the bottom by 70% of the cycle; the rest is its trail drying
    float run = (start + 1.15) / 0.7;
    float speed = run / period;
    // Fits and starts: it speeds up and slows as it goes, never stopping or going back
    float travel = phase + 0.035 * sin(phase * TAU * 3.0 + hk.y * 6.0);
    float headY = start - travel * run;
    if (p.y > start + 0.05) return 0.0;
    // The wandering path, kept inside its column
    float centre = -aspect + (column + 0.5 + (hk.y - 0.5) * 0.3) * width;
    float pathSeed = column * 7.0 + k * 3.1 + seed;
    float x = centre + (valueNoise(vec2(p.y * 2.5, pathSeed)) - 0.5) * 0.55 * width
            + (valueNoise(vec2(p.y * 11.0, pathSeed + 5.0)) - 0.5) * 0.06 * width;
    float dx = p.x - x;
    float h = 0.0;
    // The trail above the head, thinning and drying the longer ago the head went by
    if (p.y > headY) {
        float age = (p.y - headY) / speed;
        float dry = exp(-age / 1.6);
        float w = mix(0.005, 0.011, hk.y) * (0.55 + 0.45 * dry);
        // At least a pixel wide, so the trail is never broken up between pixels
        if (blocky) w = max(w, GRID * 0.6);
        float acrossTrail = dx / w;
        h = max(0.0, 1.0 - acrossTrail * acrossTrail) * w * 0.5 * dry * (1.0 - smoothstep(start - 0.05, start + 0.05, p.y));
        if (record) {
            float wet = (1.0 - smoothstep(w, w * 3.0, abs(dx))) * exp(-age / 6.0);
            streamWet = max(streamWet, wet);
        }
    }
    // The head: a drop longer than it is wide, swelling as it starts
    float rh = mix(0.014, 0.022, hk.y) * smoothstep(0.0, 0.06, phase);
    if (blocky && rh > 0.0) rh = max(rh, GRID * 1.4);
    if (rh > 0.0) {
        vec2 v = vec2(dx, p.y - headY) / rh;
        v.y *= v.y > 0.0 ? 0.45 : 1.1;
        h = max(h, max(0.0, 1.0 - dot(v, v)) * rh);
        if (record) streamWet = max(streamWet, (1.0 - smoothstep(0.8, 1.4, length(v))));
    }
    return h;
}

float rainHeight(vec2 p, float amount, float time, float seed, bool record) {
    float a = stream(p, 9.0, amount * 0.6, time, seed, record);
    float b = stream(p + vec2(0.11, 0.0), 14.0, amount * 0.35, time, seed + 2.0, record);
    // The middle of the view stays clear
    float clearMiddle = smoothstep(0.45, 0.85, length(p * vec2(0.65, 1.0)));
    if (record) streamWet *= clearMiddle;
    return max(a, b) * clearMiddle;
}

void streams(vec2 p, float amount, float time, float seed) {
    if (amount <= 0.0) return;
    float h0 = rainHeight(p, amount, time, seed, true);
    if (h0 <= 0.0) return;
    float e = blocky ? GRID : 2.0 / ScreenSize.y;
    float hx = rainHeight(p + vec2(e, 0.0), amount, time, seed, false);
    float hy = rainHeight(p + vec2(0.0, e), amount, time, seed, false);
    vec2 slope = vec2(hx - h0, hy - h0) / e;
    float cover = blocky ? step(0.0003, h0) : smoothstep(0.0, 0.0008, h0);
    // Running water is a lens too: it bends what is behind it
    bend += slope * 0.032 * cover;
    if (blocky) pixelWater = max(pixelWater, cover);
    else wetBlur = max(wetBlur, cover * 0.6);
    if (cover > beadHit) {
        beadHit = cover;
        beadNormal = -slope * 0.5;
    }
}

// Condensation: fine beads all over the wet glass, more of them the wetter it is, with bigger ones among
// them once it is properly wet. Each is a tiny lens with its own glint, and together they haze the view a
// little. Lighter across the middle of the view, and gone where a stream has just run.
void condensation(vec2 p, float amount, float seed) {
    if (amount <= 0.0) return;
    amount *= mix(0.6, 1.0, smoothstep(0.3, 0.9, length(p * vec2(0.65, 1.0))));
    float clear = 1.0 - streamWet;
    if (blocky) clear = step(0.5, clear);
    if (clear <= 0.0) return;
    for (int layer = 0; layer < 2; layer++) {
        // Blocky drops come fewer and bigger, several pixels across
        float cells = blocky ? (layer == 0 ? 14.0 : 7.0) : (layer == 0 ? 38.0 : 17.0);
        float need = (layer == 0 ? amount * 1.4 : (amount - 0.35) * 1.1) * (blocky ? 0.45 : 1.0);
        if (need <= 0.0) continue;
        vec2 q = p * cells + float(layer) * 0.37;
        vec2 cell = floor(q);
        vec2 h = hash22(cell + seed * 1.7 + float(layer) * 41.0);
        if (h.x > need) continue;
        float radius = mix(0.18, 0.42, h.y) * mix(0.7, 1.0, min(1.0, need));
        vec2 centre = cell + 0.5 + (hash22(cell + seed + 13.0 + float(layer) * 5.0) - 0.5) * (1.0 - radius * 2.0);
        vec2 v = (q - centre) / radius;
        float d = dot(v, v);
        if (d >= 1.0) continue;
        float cover = (blocky ? 1.0 : 1.0 - smoothstep(0.7, 1.0, d)) * clear;
        bend += -v * (radius / cells) * (blocky ? 0.8 : 2.0) * cover;
        if (blocky) pixelWater = max(pixelWater, cover);
        else wetBlur = max(wetBlur, cover * 0.5);
        if (cover > beadHit) {
            beadHit = cover;
            beadNormal = v;
            beadPixel = GRID * cells / radius;
        }
    }
    mist = max(mist, min(1.0, amount * 1.2) * clear * (blocky ? 0.4 : 1.0));
}

// Snow: flakes land on the glass as small, soft white blobs (out of focus, this close to the eye) and melt
// within seconds into a little bead of water that dries off. New ones keep landing while it snows, more of
// them the heavier it is. Each cell of a grid has one flake at a time, landing somewhere new each time.
void snowflakes(vec2 p, float amount, float time, float seed) {
    if (amount <= 0.0) return;
    for (int layer = 0; layer < 2; layer++) {
        float cells = layer == 0 ? 5.0 : 8.0;
        vec2 q = p * cells + float(layer) * 0.53;
        vec2 cell = floor(q);
        vec2 h = hash22(cell + seed * 5.3 + 70.0 + float(layer) * 19.0);
        float age = time / mix(5.0, 9.0, h.y) + h.x * 7.0;
        float k = floor(age);
        float t = fract(age);
        vec2 hk = hash22(cell + k * 1.37 + seed + float(layer) * 3.0);
        if (hk.x > amount * (layer == 0 ? 0.3 : 0.22)) continue;
        float radius = mix(0.14, 0.3, hk.y);
        vec2 centre = cell + 0.5 + (hash22(cell + k * 2.71 + seed + 11.0) - 0.5) * (1.0 - radius * 2.4);
        vec2 v = (q - centre) / radius;
        // White at first, shrinking as it melts from the outside in
        float melt = smoothstep(0.1, 0.65, t);
        float size = mix(1.0, 0.4, melt);
        float ragged = length(v) + (valueNoise(v * 2.2 + hk * 17.0) - 0.5) * 0.5 * (1.0 - melt);
        float flake = (1.0 - smoothstep(size * 0.35, size, ragged)) * smoothstep(0.0, 0.01, t)
                * (1.0 - smoothstep(0.45, 0.7, t));
        if (pixelSnow) flake = step(0.5, flake);
        snowCover = max(snowCover, flake);
        if (!pixelSnow) wetBlur = max(wetBlur, flake * 2.0);
        // The bead it melts into, a small dome bending the view like the rain's
        vec2 w = v / 0.6;
        float dome = 1.0 - dot(w, w);
        float wet = smoothstep(0.35, 0.6, t) * (1.0 - smoothstep(0.8, 1.0, t));
        if (dome > 0.0 && wet > 0.0) {
            float cover = smoothstep(0.0, 0.2, dome) * wet;
            if (pixelSnow) {
                // A flat pixel drop, like blocky rain's
                cover = step(0.3, cover);
                bend += -2.0 * w * 0.032 * cover;
                pixelWater = max(pixelWater, cover);
                continue;
            }
            bend += -2.0 * w * 0.032 * cover;
            wetBlur = max(wetBlur, cover * 0.6);
            if (cover > beadHit) {
                beadHit = cover;
                beadNormal = w;
            }
        }
    }
}

// A sheet of water: the whole glass wet and wavering, draining from the top down.
void sheet(vec2 p, float amount, float time) {
    if (amount <= 0.0) return;
    float level = mix(-1.25, 1.3, amount) + (valueNoise(vec2(p.x * 3.0, time * 0.5)) - 0.5) * 0.18;
    float wet = 1.0 - smoothstep(level - 0.04, level + 0.02, p.y);
    if (pixelSheet) wet = step(0.5, wet);
    if (wet <= 0.0) return;
    vec2 flow = p * vec2(5.0, 1.6) + vec2(0.0, time * 1.4);
    vec2 wave = vec2(valueNoise(flow) - 0.5, valueNoise(flow + 17.0) - 0.5);
    bend += wave * 0.035 * wet;
    waterOn = max(waterOn, wet);
    if (pixelSheet) {
        pixelWater = max(pixelWater, wet);
        return;
    }
    wetBlur = max(wetBlur, 1.6 * wet);
    // The meniscus along the draining edge catches the light
    float lipDistance = (p.y - level) * 40.0;
    float lip = exp(-lipDistance * lipDistance) * wet;
    if (lip > beadHit) {
        beadHit = lip * 0.6;
        beadNormal = vec2(0.0, 1.0);
    }
}

void weather(vec2 p, vec4 layer, float rim, float time, float runAmount) {
    streamWet = 0.0;
    // Blocky rain is worked out once per pixel of the grid
    vec2 rp = blocky ? snapped(p) : p;
    // Streams while it rains, and off condensation that has built up past what the glass can hold
    streams(rp, max(runAmount * smoothstep(0.02, 0.2, layer.x), smoothstep(0.7, 1.0, layer.x) * 0.4), time, layer.w);
    condensation(rp, layer.x, layer.w);
    snowflakes(pixelSnow ? snapped(p) : p, layer.y, time, layer.w);
    sheet(pixelSheet ? snapped(p) : p, layer.z, time);
    waterOn = max(waterOn, clamp(max(max(streamWet, beadHit * 1.4), max(mist * 1.5, pixelWater)), 0.0, 1.0));
}

// A blood splatter: a lumpy blob, satellite droplets thrown out around it and streaks where it ran.
float splat(vec2 p, vec4 s) {
    if (s.w <= 0.0) return 0.0;
    vec2 d = (p - s.xy) / s.z;
    float r = length(d);
    if (r > 2.6) return 0.0;
    float seed = s.x * 17.0 + s.y * 31.0;
    float lumps = valueNoise(d * 2.2 + seed) * 0.6 + valueNoise(d * 6.0 - seed) * 0.4;
    float blob = 1.0 - smoothstep(0.45, 0.75, r + (lumps - 0.5) * 0.7);
    // Droplets flung outward, smaller further out
    vec2 sq = d * 3.0;
    vec2 cell = floor(sq);
    vec2 h = hash22(cell + seed);
    if (h.x > 1.0 - 0.5 / (1.0 + r * r) && r > 0.55) {
        float size = mix(0.1, 0.3, h.y * h.y);
        vec2 c = cell + size + (1.0 - size * 2.0) * hash22(cell + seed + 5.0);
        // Flung outward: stretched along the line from the blob
        vec2 outward = normalize(d);
        vec2 e = sq - c;
        e = vec2(dot(e, outward) * 0.6, dot(e, vec2(-outward.y, outward.x)));
        blob = max(blob, 1.0 - smoothstep(size * 0.6, size, length(e)));
    }
    // A run or two down from the blob
    float drip = 0.0;
    for (int i = 0; i < 2; i++) {
        vec2 hh = hash22(vec2(float(i), seed));
        float x = (hh.x - 0.5) * 0.9;
        float len = 0.6 + hh.y * 1.4;
        if (d.y < 0.0 && d.y > -len) {
            float w = mix(0.07, 0.02, -d.y / len);
            drip = max(drip, 1.0 - smoothstep(w * 0.6, w, abs(d.x - x)));
        }
    }
    return clamp(max(blob, drip * 0.85) * s.w, 0.0, 1.0);
}

// Blood the hand has dragged: pulled out to the right the way the hand went, in streaks from its fingers,
// thinning as it goes, with a stain left where the blob was.
float smearOf(vec2 p, vec4 s) {
    vec2 d = (p - s.xy) / s.z;
    if (d.x < -1.0 || d.x > 7.0 || abs(d.y) > 1.8) return 0.0;
    float seed = s.x * 17.0 + s.y * 31.0;
    float along = max(d.x, 0.0);
    // Wider the further it is dragged, and wavering up and down
    float height = 0.7 + along * 0.08;
    float wander = (valueNoise(vec2(along * 0.6, seed)) - 0.5) * 0.3;
    float band = 1.0 - smoothstep(height * 0.6, height, abs(d.y + wander));
    float begin = smoothstep(-1.0, -0.3, d.x);
    float thin = exp(-along / mix(2.0, 3.5, hash12(vec2(seed, 2.0))));
    float streaks = valueNoise(vec2(d.y * 6.0, along * 0.35 + seed)) * 0.65
            + valueNoise(vec2(d.y * 17.0, along * 0.8 - seed)) * 0.35;
    streaks = smoothstep(0.25, 0.75, streaks);
    float stain = (1.0 - smoothstep(0.3, 0.8, length(d))) * 0.5;
    return clamp(max(band * begin * thin * mix(0.35, 1.0, streaks), stain) * s.w, 0.0, 1.0);
}

// The wet film the hand leaves: streaks across the way it went, strongest where the hand passed
float wetStreaks(vec2 p) {
    float streaks = valueNoise(vec2(p.y * 26.0, p.x * 1.5)) * 0.7 + valueNoise(vec2(p.y * 70.0, p.x * 4.5)) * 0.3;
    return smoothstep(0.4, 0.85, streaks) * (1.0 - 0.6 * smoothstep(0.55, 1.0, abs(p.y + 0.05)));
}

// Every impact's cracks at p, into the crack globals (unmasked; push in pixels, before scaling)
void cracks(vec2 uv, vec2 p, float scale) {
    line = 0.0;
    halo = 0.0;
    frost = 0.0;
    push = vec2(0.0);
    glint = 0.0;
    shade = 0.0;
    shardShift = vec2(0.0);
    shardLight = 0.0;
    // Blocky cracks are worked out per block of screen pixels, so they come out chunky like the frame
    float cell = max(2.0, floor(3.0 * scale));
    vec2 cellUv = (floor(uv * ScreenSize / cell) + 0.5) * cell / ScreenSize;
    px = 2.0 * cell / ScreenSize.y;
    lineWidth = px;
    // Realistic cracks are worked out per screen pixel instead
    bool realCracks = !pixelStyle(PX_CRACKS);
    if (realCracks) {
        px = 2.0 / ScreenSize.y;
        lineWidth = px * max(1.0, scale);
    }
    vec2 cp = realCracks ? p : (cellUv * 2.0 - 1.0) * vec2(aspect, 1.0);
    vec4 impacts[IMPACTS] = vec4[IMPACTS](Crack0, Crack1, Crack2, Crack3, Crack4);
    for (int i = 0; i < IMPACTS; i++) {
        // Each impact sits where the glass was struck and grows with the wear from when it started
        float grow = clamp((Glass.x - impacts[i].z) / 0.4, 0.0, 1.0);
        if (grow <= 0.0) continue;
        vec2 at = impacts[i].xy * vec2(aspect * 0.8, 0.76);
        if (realCracks) rImpact(cp, at, grow, impacts[i].w);
        else impact(cp, at, grow, impacts[i].w);
    }
    push += shardShift;
}

// The cache holds 8 bits a channel: signed values go in round 128
float encode(float v, float range) {
    return clamp(v / range * 127.0 + 128.0, 0.0, 255.0) / 255.0;
}

float decode(float c, float range) {
    return (c * 255.0 - 128.0) / 127.0 * range;
}

// Specks of dust at one size: a cell grid, each cell holding a speck by chance, soft-edged
float dustMotes(vec2 p, float cells, float chance, float small, float big) {
    vec2 q = p * cells;
    vec2 c = floor(q);
    vec2 h = hash22(c + 91.0 + Glass.z);
    if (h.x > chance) return 0.0;
    vec2 at = c + 0.25 + 0.5 * hash22(c + 7.0 + Glass.z);
    float radius = mix(small, big, h.y);
    float edge = cells * 2.0 / ScreenSize.y;
    return 1.0 - smoothstep(radius - edge * 0.5, radius + edge * 0.5, length(q - at));
}

// Ice needles at one size: each cell grows one, pointing inward give or take spread, now and then branching off
// at sixty degrees as feathers of frost do; a thin bright line
float frostNeedles(vec2 p, float cells, float angle, float spread, float salt, float pxs) {
    vec2 q = p * cells;
    vec2 c = floor(q);
    float best = 0.0;
    float w = pxs * cells;
    for (int y = -1; y <= 1; y++) {
        for (int x = -1; x <= 1; x++) {
            vec2 cell = c + vec2(float(x), float(y));
            vec2 h = hash22(cell + salt + Glass.z);
            vec2 h2 = hash22(cell + salt + 19.0);
            if (fract(h.x * 13.7 + h.y * 7.1) > 0.55) continue;
            float a = angle + (h2.x - 0.5) * spread + (h2.y > 0.6 ? (h2.y > 0.8 ? 1.05 : -1.05) : 0.0);
            vec2 dir = dirOf(a);
            vec2 at = cell + h;
            float len = 0.7 + 0.8 * h.y;
            vec2 v = q - at;
            float t = clamp(dot(v, dir), 0.0, len);
            float dist = length(v - dir * t);
            best = max(best, (1.0 - smoothstep(w * 0.4, w * 1.3, dist)) * (1.0 - t / len * 0.7));
        }
    }
    return best;
}

// How far in from the rim the glass left in a broken-out lens reaches at the k-th point round it: mostly a
// narrow jagged lip, here and there a long shard
float shardDepth(float k, float salt) {
    vec2 h = hash22(vec2(k, Glass.z + salt));
    float tooth = mod(k, 2.0) < 1.0 ? 1.0 : 0.45;
    return h.x > 0.8 ? mix(0.2, 0.38, h.y) : mix(0.03, 0.14, h.y * h.y) * tooth;
}

void main() {
    vec2 uv = texCoord;
    vec2 overlayUv = vec2(uv.x, 1.0 - uv.y);
    vec4 frame = texture(Sampler1, overlayUv);
    float frameAlpha = frame.a * Glass.y;
    vec3 clean = textureLod(Sampler0, uv, 0.0).rgb;

    if (Glass.w < 0.5) {
        fragColor = vec4(mix(clean, frame.rgb, frameAlpha), 1.0);
        return;
    }

    aspect = ScreenSize.x / ScreenSize.y;
    pixelParts = int(Style.x + 0.5);
    blocky = pixelStyle(PX_RAIN);
    pixelSnow = pixelStyle(PX_SNOW);
    pixelSheet = pixelStyle(PX_WATER);
    vec2 p = (uv * 2.0 - 1.0) * vec2(aspect, 1.0);
    float glassMask = 1.0 - frame.a;
    // Distance in from the frame, in screen heights (64 overlay texels make 0.71); frameless glass is
    // bounded by the screen itself
    frameless = Glass.y <= 0.0;
    float rim = frameless
            ? 2.0 * min(min(uv.x, 1.0 - uv.x) * aspect, min(uv.y, 1.0 - uv.y))
            : texture(Sampler2, overlayUv).r * 0.711;
    float time = Breath.w;
    float scale = clamp(ScreenSize.y / 1080.0, 0.6, 2.5);

    // Working the cracks out into the cache
    if (CrackPass.x > 0.5) {
        cracks(uv, p, scale);
        fragColor = CrackPass.x < 1.5
                ? clamp(vec4(line, glint, shade, halo), 0.0, 1.0)
                : vec4(clamp(frost, 0.0, 1.0), encode(shardLight, 1.0), encode(push.x, 16.0), encode(push.y, 16.0));
        return;
    }

    // ---- The glass ----
    // Toward the rim the glass curves away: the image is pulled in, softens and splits into colours.
    // Frameless glass curves away well outside the view: only a hint of it shows at the screen's edges
    // Pixel style bends it in whole pixels, without the softening or the colours; the darkening is the same
    bool lensOn = Style.y > 0.5;
    bool pixelLens = pixelStyle(PX_LENS);
    float band = 0.0;
    if (lensOn) {
        band = frameless ? 0.35 * (1.0 - smoothstep(0.0, 0.18, rim)) : 1.0 - smoothstep(0.0, 0.42, rim);
        band *= band;
    }
    vec2 n = p / vec2(aspect, 1.0);   // lens space, about 1 at the screen's edges
    float rho = length(n);
    vec2 toCentre = -p;

    // How far in from the edge of the lens itself: a gas mask's lens runs on past the view, out to its rubber
    vec2 lensM = n * vec2(0.97, 1.0) + vec2(0.0, 0.06);
    float lensE = length(lensM * vec2(1.0, lensM.y < 0.0 ? 1.1 : 0.96));
    float lensEdge = frameless ? min(rim, max(0.0, 1.25 - lensE) * 0.8) : rim;

    // ---- Broken out ----
    // Worn right through, the glass is gone but for a jagged ring of it left in the rim, its broken edge
    // catching the light; through the hole the view is plain
    float breakEdge = 0.0;
    float remnant = 0.0;  // the glass left in the rim of a broken-out lens, more stressed toward its edge
    if (CrackPass.z > 0.5) {
        float around = (atan(n.y, n.x) / TAU + 0.5);
        float a1 = around * 26.0, a2 = around * 53.0;
        float k1 = floor(a1), k2 = floor(a2);
        float depth = mix(shardDepth(k1, 61.0), shardDepth(mod(k1 + 1.0, 26.0), 61.0), fract(a1))
                + (mix(hash12(vec2(k2, Glass.z + 7.0)), hash12(vec2(mod(k2 + 1.0, 53.0), Glass.z + 7.0)), fract(a2)) - 0.5) * 0.035;
        float pxs = 2.0 / ScreenSize.y;
        float left = 1.0 - smoothstep(depth - pxs, depth + pxs, lensEdge);
        breakEdge = (1.0 - smoothstep(pxs * 0.5, pxs * 3.5 * max(1.0, scale), abs(lensEdge - depth))) * glassMask;
        remnant = left * glassMask * (1.0 - smoothstep(depth - 0.05, depth, lensEdge) * 0.5);
        glassMask *= left;
        band *= left;
    }
    vec2 offset = toCentre * 0.045 * band;
    if (pixelLens) offset = floor(offset / GRID + 0.5) * GRID;

    // ---- Cracks ----
    // Worked out into the cache only when they change, and read back here
    bool realCracks = !pixelStyle(PX_CRACKS);
    line = 0.0;
    halo = 0.0;
    frost = 0.0;
    push = vec2(0.0);
    glint = 0.0;
    shade = 0.0;
    shardLight = 0.0;
    if (CrackPass.y > 0.5 && glassMask > 0.0) {
        ivec2 texel = ivec2(gl_FragCoord.xy);
        vec4 ca = texelFetch(Sampler3, texel, 0);
        vec4 cb = texelFetch(Sampler4, texel, 0);
        line = ca.x * glassMask;
        glint = ca.y;
        shade = ca.z * glassMask;
        halo = ca.w * glassMask;
        frost = cb.x * glassMask;
        shardLight = decode(cb.y, 1.0) * glassMask;
        push = vec2(decode(cb.z, 16.0), decode(cb.w, 16.0)) * glassMask * scale;
    }

    // ---- Weather on the outside ----
    bend = vec2(0.0);
    wetBlur = 0.0;
    beadHit = 0.0;
    beadNormal = vec2(0.0);
    snowCover = 0.0;
    mist = 0.0;
    pixelWater = 0.0;
    beadPixel = 0.0;
    waterOn = 0.0;
    float wiping = Wipe.z;
    float handX = mix(-aspect - WIPE_OVERSHOOT, aspect + WIPE_OVERSHOOT, Wipe.x);
    // How far behind the hand's edge: positive to its left, where it has already wiped
    float across = handX - p.x;
    float behindHand = wiping * smoothstep(-0.02, 0.04, across);
    if (glassMask > 0.0) {
        if (behindHand < 1.0) weather(p, WetOld, rim, time, Wipe.w);
        if (behindHand > 0.0) {
            vec2 b0 = bend;
            float w0 = wetBlur, h0 = beadHit, s0 = snowCover, m0 = mist, x0 = pixelWater, o0 = waterOn;
            vec2 n0 = beadNormal;
            float bp0 = beadPixel;
            bend = vec2(0.0);
            wetBlur = 0.0;
            beadHit = 0.0;
            snowCover = 0.0;
            mist = 0.0;
            pixelWater = 0.0;
            waterOn = 0.0;
            weather(p, WetNew, rim, time, Wipe.w);
            waterOn = mix(o0, waterOn, behindHand);
            pixelWater = behindHand > 0.5 ? pixelWater : x0;
            bend = mix(b0, bend, behindHand);
            wetBlur = mix(w0, wetBlur, behindHand);
            snowCover = mix(s0, snowCover, behindHand);
            mist = mix(m0, mist, behindHand);
            beadNormal = behindHand > 0.5 ? beadNormal : n0;
            beadPixel = behindHand > 0.5 ? beadPixel : bp0;
            beadHit = mix(h0, beadHit, behindHand);
        }
        // The water the hand pushes ahead of it
        if (wiping > 0.5) {
            float ahead = (across + 0.07) * 22.0;
            float wave = exp(-ahead * ahead) * max(WetOld.x, max(WetOld.y, WetOld.z));
            bend += vec2(0.03, 0.0) * wave;
            wetBlur = max(wetBlur, wave * 2.0);
        }
        bend *= glassMask;
        wetBlur *= glassMask;
        beadHit *= glassMask;
        snowCover *= glassMask;
        mist *= glassMask;
        pixelWater *= glassMask;
        waterOn *= glassMask;
    }

    // A gas mask's lens is wider than the view, so only its edge shows: dark and out of focus, the outline
    // uneven where the rubber seals to the face, closest at the bottom corners
    float maskEdge = 0.0;
    if (frameless && lensOn) {
        float e = lensE + (valueNoise(vec2(atan(lensM.y, lensM.x) * 2.5 + Glass.z, 0.5)) - 0.5) * 0.14;
        maskEdge = smoothstep(0.86, 1.32, e);
    }

    // Through a pixel drop the view is one flat pixel, bent by a whole pixel's worth
    vec2 base = pixelWater > 0.0 ? toUv(snapped(p)) : uv;
    vec2 pos = base + offset / vec2(aspect, 1.0) * 0.5 + push / ScreenSize + bend / vec2(aspect, 1.0) * 0.5;
    float lod = (pixelLens ? 0.0 : band * 1.5) + maskEdge * 3.5 + frost * 2.5 + wetBlur;

    // Lateral chromatic aberration: green and blue magnified slightly less than red toward the rim.
    vec2 dir = rho > 1.0e-3 ? n / rho : vec2(1.0, 0.0);
    vec2 fringe = dir * (pixelLens ? 0.0 : band * 0.006) / vec2(aspect, 1.0) + bend * 0.08;
    vec3 color;
    color.r = scene(pos, lod).r;
    color.g = scene(pos - fringe * 0.5, lod).g;
    color.b = scene(pos - fringe, lod).b;

    // Light reaching the glass, from a blurred view of the scene
    vec3 ambient = (scene(vec2(0.3, 0.3), 5.0) + scene(vec2(0.7, 0.3), 5.0)
            + scene(vec2(0.3, 0.7), 5.0) + scene(vec2(0.7, 0.7), 5.0)) * 0.25;
    float light = clamp(luma(ambient) * 1.3 + 0.1, 0.15, 1.0);

    // Crushed glass scatters light: a milky, blurred spot.
    color = mix(color, color * 0.55 + vec3(0.5 * light + 0.08), frost * 0.5);

    // Condensation scatters a little of the light: a faint haze over the beaded glass
    if (mist > 0.0) color = mix(color, scene(pos, 3.0) * 0.92 + vec3(0.07 * light), mist * 0.3);

    // ---- Breath on the inside ----
    // Every exhale blooms up from the bottom of the mask and fades; the cold makes it thicker, and a
    // spent filter leaves the whole glass fogged.
    // Pixel style fogs it in flat steps, without the blur
    float fog = 0.0;
    if (glassMask > 0.0 && (Breath.x > 0.0 || Breath.y > 0.0)) {
        bool pixelFog = pixelStyle(PX_BREATH);
        vec2 fp = pixelFog ? snapped(p) : p;
        float exhale = Breath.x;
        float strength = 0.45 + Breath.z * 0.4 + Breath.y * 0.3;
        vec2 bq = (fp - vec2(0.0, -1.2)) / vec2(1.6, 1.0);
        float reach = 0.5 + 0.95 * exhale;
        float wisps = valueNoise(fp * 3.0 + vec2(0.0, -time * 0.25)) - 0.5;
        float bloom = 1.0 - smoothstep(reach * 0.45, reach, length(bq) + wisps * 0.35);
        fog = bloom * smoothstep(0.0, 0.5, exhale) * strength;
        // The spent-filter fog clings to the rim and the bottom first
        float clammy = Breath.y * (0.45 + 0.55 * (1.0 - smoothstep(0.0, 0.5, pixelFog ? rimAt(fp) : rim)))
                * (0.75 + 0.5 * valueNoise(fp * 2.2 + 4.0));
        fog = clamp(max(fog, clammy) * glassMask, 0.0, 0.9);
        if (pixelFog) fog = min(stepped(fog), 0.8);
        if (fog > 0.0) {
            vec3 misted = pixelFog ? color : scene(pos, 3.5 + fog * 1.5);
            color = mix(color, misted * 0.78 + vec3(0.2 * light + 0.05), fog);
        }
    }

    // ---- Beads, snow, blood ----
    if (pixelWater > 0.0) {
        // Blocky: tinted flat like the game's water, a darker pixel rim low on the right of each drop and a
        // faint light blue pixel up on its left
        vec3 water = vec3(0.25, 0.46, 0.89);
        color = mix(color, color * (0.7 + 0.3 * water) + water * (0.03 + 0.05 * light), pixelWater * 0.6);
        if (beadPixel > 0.0) {
            // The rim: pixels whose neighbour below or to the right is already off the drop
            vec2 v = beadNormal;
            if (length(v + vec2(beadPixel, 0.0)) >= 1.0 || length(v - vec2(0.0, beadPixel)) >= 1.0) {
                if (v.x > -0.2 && v.y < 0.2) color *= 1.0 - 0.3 * pixelWater;
            }
            // The light pixel, up on the left: light blue, 90% see-through
            vec2 hl = (v - vec2(-0.4, 0.4)) / beadPixel;
            if (max(abs(hl.x), abs(hl.y)) < 0.5) {
                color = mix(color, vec3(0.62, 0.82, 1.0) * (0.35 + 0.6 * light), 0.1 * pixelWater);
            }
        }
    } else if (beadHit > 0.0) {
        // Each bead has a dark rim where it bends light away and a bright spot from the sky above
        float r = length(beadNormal);
        float edgeDark = smoothstep(0.6, 1.0, r) * beadHit;
        color *= 1.0 - edgeDark * 0.3;
        vec2 hl = beadNormal - vec2(-0.32, 0.42);
        float spec = exp(-dot(hl, hl) * 22.0) * beadHit;
        color += vec3(0.85, 0.9, 1.0) * spec * (0.1 + 0.3 * light);
    }
    if (snowCover > 0.0) {
        // A flake scatters what comes through it: a soft white blur, lit by what is behind it
        float c = clamp(snowCover, 0.0, 1.0) * (pixelSnow ? 0.92 : 1.0);
        vec3 through = pixelSnow ? color : scene(pos, 4.0);
        vec3 white = through * 0.35 + vec3(0.86, 0.88, 0.92) * (0.2 + 0.65 * light);
        color = mix(color, white, c);
    }
    // Blood: splats ahead of the hand; behind it, and once wiped, dragged out into smears that the next
    // wipe thins out further
    float anyBlood = abs(Splat0.w) + abs(Splat1.w) + abs(Splat2.w) + abs(Splat3.w) + abs(Splat4.w) + abs(Splat5.w);
    if (glassMask > 0.0 && anyBlood > 0.0) {
        vec4 splats[6] = vec4[6](Splat0, Splat1, Splat2, Splat3, Splat4, Splat5);
        vec4 tints[6] = vec4[6](SplatTint0, SplatTint1, SplatTint2, SplatTint3, SplatTint4, SplatTint5);
        // Pixel blood is worked out once per pixel of the frames' grid
        bool pixelBlood = pixelStyle(PX_BLOOD);
        vec2 bp = pixelBlood ? snapped(p) : p;
        float blood = 0.0, film = 0.0, wet = 0.0, hidden = 1.0;
        vec3 bloodTint = vec3(0.0), filmTint = vec3(0.0);
        vec4 thickest = vec4(0.0);
        // Water on the glass takes blood up: what runs down from a splat above is pink with it
        float carried = 0.0;
        vec3 carriedTint = vec3(0.0);
        float runDown = 0.05 + 0.1 * valueNoise(vec2(bp.x * 40.0, 3.0));
        // a stream that ran through blood carries it a long way down, fading
        float streamDown = 0.15 + 0.35 * valueNoise(vec2(bp.x * 25.0, 8.0));
        for (int i = 0; i < 6; i++) {
            vec4 sp = splats[i];
            if (sp.w == 0.0) continue;
            bool smeared = sp.w < 0.0;
            sp.w = abs(sp.w);
            float fresh = smeared ? 0.0 : splat(bp, sp) * (1.0 - behindHand);
            float dragged = smearOf(bp, sp) * (smeared ? mix(1.0, 0.45, behindHand) : 0.75 * behindHand);
            if (fresh > blood) {
                blood = fresh;
                bloodTint = tints[i].rgb;
                wet = tints[i].a;
                thickest = sp;
                hidden = 1.0 - behindHand;
            }
            if (dragged > film) {
                film = dragged;
                filmTint = tints[i].rgb;
            }
            if (waterOn > 0.02) {
                float up = smeared ? smearOf(bp + vec2(0.0, runDown), sp) * 0.6
                        : splat(bp + vec2(0.0, runDown), sp) * (1.0 - behindHand)
                          + smearOf(bp + vec2(0.0, runDown), sp) * 0.6 * behindHand;
                up = max(up, max(fresh, dragged) * 0.8);
                if (streamWet > 0.05) {
                    float far = smeared ? smearOf(bp + vec2(0.0, streamDown), sp) * 0.6 : splat(bp + vec2(0.0, streamDown), sp);
                    up = max(up, far * streamWet * 0.8);
                }
                if (up > carried) {
                    carried = up;
                    carriedTint = tints[i].rgb;
                }
            }
        }
        // Where water sits on blood it thins it out; where it has run on from blood it carries the colour
        float dilute = waterOn * 0.55;
        blood *= 1.0 - dilute;
        film *= 1.0 - dilute * 0.6;
        float pink = clamp(waterOn * carried * 1.3, 0.0, 1.0) * glassMask;
        film *= glassMask;
        blood *= glassMask;
        if (pixelBlood) {
            // Flat, in two or three shades: a thin smear one step, a splat solid, with a darker pixel along its
            // lower right edge and, while wet, a light one up on its left like the game's water
            film = floor(film * 3.0 + 0.35) / 3.0;
            if (pink > 0.15) color = mix(color, color * (0.6 + carriedTint * 0.9) + carriedTint * 0.04, 0.5);
            if (film > 0.0) color = mix(color, color * filmTint * 1.1 + filmTint * 0.05, film * 0.65);
            if (blood > 0.2) {
                float solid = blood > 0.5 ? 1.0 : 0.6;
                color = mix(color, color * bloodTint * 0.6 + bloodTint * 0.12, solid * 0.92);
                float below = splat(snapped(p + vec2(GRID, -GRID)), thickest) * hidden;
                float above = splat(snapped(p + vec2(-GRID, GRID)), thickest) * hidden;
                if (below < 0.2) color *= 0.62;
                else if (above < 0.2 && wet > 0.0) color = mix(color, bloodTint * 1.6 + 0.25, 0.45 * wet);
            }
        } else {
            // Blood-tinged water: the view through it washed pink-red, paler than blood
            if (pink > 0.0) color = mix(color, color * (0.55 + carriedTint * 1.0) + carriedTint * 0.05, pink * 0.6);
            // A thin film of it, the view tinted through it
            if (film > 0.0) color = mix(color, color * filmTint * 1.1 + filmTint * 0.05, film * 0.6);
            if (blood > 0.0) {
                // Thin at the edges, the view coming through tinted; thick in the middle, dark and nearly opaque
                float thick = smoothstep(0.35, 1.0, blood);
                vec3 through = color * bloodTint * 0.85 + bloodTint * 0.05;
                vec3 body = bloodTint * mix(0.35, 0.18, thick) + color * bloodTint * 0.2;
                color = mix(color, mix(through, body, thick * 0.8), min(1.0, blood * 1.15) * 0.92);
                // Wet blood stands up off the glass: lit along its edges facing the light, shadowed along the
                // far ones, and with a small sharp glint, dulling as it dries
                float e = 0.006;
                vec2 slope = vec2(splat(p + vec2(e, 0.0), thickest) - splat(p - vec2(e, 0.0), thickest),
                        splat(p + vec2(0.0, e), thickest) - splat(p - vec2(0.0, e), thickest)) / (2.0 * e) * hidden;
                vec2 toLight = normalize(vec2(-0.55, 0.85));
                float facing = dot(-slope, toLight) * thickest.z;
                float sheen = smoothstep(0.4, 2.0, facing) * (1.0 - thick * 0.6);
                float glintSpot = smoothstep(2.0, 3.5, facing);
                float back = smoothstep(0.4, 2.5, -facing);
                color *= 1.0 - back * 0.35 * blood;
                // watered down it stays wet-looking however long it has been there
                float shine = max(wet, waterOn * 0.7);
                color += (bloodTint * 0.9 + 0.12) * sheen * 0.5 * shine * blood + vec3(0.95, 0.85, 0.85) * glintSpot * 0.6 * shine * blood;
            }
        }
    }

    // ---- Grime on the outside, and frost ----
    if (glassMask > 0.0) {
        vec4 grime = mix(GrimeOld, GrimeNew, behindHand);
        vec2 residue = mix(Residue.zw, Residue.xy, behindHand);
        vec2 inward = -n / max(rho, 1.0e-4);
        float rimNear = 1.0 - smoothstep(0.0, 0.55, lensEdge);
        float low = clamp(0.5 - 0.5 * n.y, 0.0, 1.0);
        // Pixel style grime is worked out once per pixel of the frames' grid, shaded flat without blur
        vec2 gp = snapped(p);
        bool anyPixel = (pixelParts & (PX_DUST | PX_SOOT | PX_FROST)) != 0;
        float gEdge = anyPixel ? lensEdgeAt(gp) : lensEdge;
        float gRimNear = 1.0 - smoothstep(0.0, 0.55, gEdge);
        float gLow = clamp(0.5 - 0.5 * gp.y, 0.0, 1.0);
        if (grime.y > 0.0) {
            // Dust: a fine film the light scatters in, in patches, thicker toward the rim and low down, with motes
            // and grit of every size caught in it; the motes light up against the light behind them
            bool pix = pixelStyle(PX_DUST);
            vec2 q = pix ? gp : p;
            float patches = valueNoise(q * 2.2 + 3.0 + Glass.z) * 0.6 + valueNoise(q * 6.0 - 7.0) * 0.4;
            float density = clamp(grime.y * (0.35 + 0.9 * (pix ? gRimNear : rimNear) + 0.45 * (pix ? gLow : low))
                    * smoothstep(0.15, 0.7, patches + 0.1), 0.0, 1.0) * glassMask;
            vec3 sand = vec3(0.76, 0.68, 0.55);
            if (pix) {
                density = stepped(density);
                color = mix(color, color * 0.8 + sand * (0.12 + 0.3 * light), density * 0.6);
                // Motes and grit a pixel each
                float motes = step(0.5, dustMotes(q, 45.0, density * 0.05, 0.25, 0.4));
                float grit = step(0.5, dustMotes(q, 28.0, density * 0.03, 0.15, 0.25));
                color += vec3(1.0, 0.95, 0.85) * motes * (0.04 + 0.14 * light) * glassMask;
                color = mix(color, sand * (0.15 + 0.3 * light), grit * 0.6 * glassMask);
            } else {
                color = mix(color, scene(pos, 2.0 + density * 2.0) * 0.8 + sand * (0.12 + 0.3 * light), density * 0.6);
                float motes = dustMotes(p, 95.0, density * 0.07, 0.2, 0.38) * 0.6 + dustMotes(p, 45.0, density * 0.04, 0.15, 0.3);
                float grit = dustMotes(p, 28.0, density * 0.02, 0.08, 0.16);
                color += vec3(1.0, 0.95, 0.85) * clamp(motes, 0.0, 1.0) * (0.04 + 0.14 * light) * glassMask;
                color = mix(color, sand * (0.15 + 0.3 * light), grit * 0.6 * glassMask);
            }
        }
        bool pixelSoot = pixelStyle(PX_SOOT);
        if (grime.z > 0.0) {
            // Soot from a fire: a grainy brown-black film, streaked where the smoke rose past the glass, heaviest
            // low down and round the rim
            vec2 q = pixelSoot ? gp : p;
            float blot = valueNoise(q * 2.4 + 21.0 + Glass.z) * 0.6 + valueNoise(q * 6.5 - 9.0) * 0.4;
            float rise = valueNoise(vec2(q.x * 3.2, q.y * 0.9 - 3.0) + Glass.z);
            float grain = valueNoise(q * 90.0);
            float s = grime.z * (0.05 + 0.45 * blot + 0.2 * rise + 0.55 * (pixelSoot ? gLow : low)
                    + 0.45 * (pixelSoot ? gRimNear : rimNear)) - 0.2;
            s = smoothstep(0.0, 0.8, s) * (0.9 + 0.2 * grain) * glassMask;
            if (pixelSoot) s = stepped(s);
            vec3 dulled = pixelSoot ? color : scene(pos, 1.5 + s * 2.0);
            color = mix(color, dulled * vec3(0.30, 0.27, 0.23) + vec3(0.012, 0.010, 0.008), clamp(s, 0.0, 1.0) * 0.9);
        }
        if (residue.x > 0.0) {
            // Wiping does not lift soot, only smears it across the way the hand went
            float st = wetStreaks((pixelSoot ? gp : p) * vec2(1.0, 0.8) + vec2(0.0, 0.13));
            float s = clamp(residue.x * (0.3 + st * 1.2), 0.0, 1.0) * glassMask;
            if (pixelSoot) s = stepped(s);
            color = mix(color, color * 0.3 + vec3(0.015), s * 0.65);
        }
        if (grime.w > 0.0) {
            // Frost: ice creeping in from the rim. Behind its front it is a rough white crust of crystals the view
            // only blurs through; at the front it grows in feathers, needles reaching inward with smaller ones
            // branching off them, and here and there a crystal facet glitters
            bool pix = pixelStyle(PX_FROST);
            vec2 q = pix ? gp : p;
            float wander = valueNoise(q * 3.5 + 5.0 + Glass.z) * 0.6 + valueNoise(q * 9.0 - 2.0) * 0.3 + valueNoise(q * 23.0) * 0.1;
            float front = (pix ? gEdge : lensEdge) + (wander - 0.5) * 0.3 - (0.03 + grime.w * 0.45);
            float feather = 1.0 - smoothstep(-0.02, 0.09, front);
            if (feather > 0.0) {
                float cover = (1.0 - smoothstep(-0.03, 0.0, front)) * glassMask;
                float thick = smoothstep(0.0, 0.25, -front);
                vec2 qn = q / vec2(aspect, 1.0);
                vec2 in2 = pix ? -qn / max(length(qn), 1.0e-4) : inward;
                float angle = atan(in2.y, in2.x);
                float pxs = pix ? GRID : 2.0 / ScreenSize.y;
                float needle = max(frostNeedles(q, 18.0, angle, 0.6, 3.0, pxs),
                        frostNeedles(q, 38.0, angle, 1.2, 17.0, pxs) * 0.7);
                float crust = valueNoise(q * 14.0) * 0.6 + valueNoise(q * 40.0) * 0.4;
                if (pix) {
                    cover = step(0.5, cover);
                    thick = stepped(thick);
                    needle = step(0.4, needle);
                    feather = step(0.5, feather);
                    crust = stepped(crust);
                }
                vec3 ice = vec3(0.86, 0.91, 0.97) * (0.3 + 0.6 * light);
                vec3 frosted = (pix ? color : scene(pos, 3.0 + 2.0 * thick)) * 0.5 + ice * (0.55 + 0.25 * crust);
                color = mix(color, frosted, cover * mix(0.35, 0.92, thick));
                color = mix(color, ice * 1.15, needle * feather * (1.0 - thick) * 0.8 * glassMask);
                float sparkle = step(0.9985, hash12(floor(pix ? q / GRID : p * 220.0) + Glass.z)) * cover;
                color += vec3(0.9, 0.95, 1.0) * sparkle * (0.2 + 0.6 * light);
            }
        }
    }

    // The wet film the hand leaves: streaks across the way it went that waver the view, thinning as they dry
    float smear = Wipe.y * mix(1.0, behindHand, wiping) * glassMask;
    if (smear > 0.0 && blocky) {
        // Flat, a pixel at a time, like the blocky rain it is
        float s = stepped(wetStreaks(snapped(p)) * smear);
        color = mix(color, color * 0.92 + vec3(0.06 * light), s * 0.65);
    } else if (smear > 0.0) {
        float st0 = wetStreaks(p);
        float st1 = wetStreaks(p + vec2(0.0, 0.004));
        float s = st0 * smear;
        vec2 waved = pos + vec2(0.0, (st1 - st0) * 0.012);
        vec3 smeared = scene(waved, 1.5 + 1.5 * s);
        color = mix(color, smeared * 0.96 + vec3(0.06 * light), s * 0.65);
        color += vec3(0.9, 0.93, 1.0) * clamp(abs(st1 - st0) * 6.0, 0.0, 1.0) * smear * 0.12 * light;
    }

    // ---- The glass's own surface ----
    // A crack is a thin bright line where its faces catch the light, with a slight shadow beside it.
    if (realCracks) {
        // Each loose piece tilted a little to the light; a faint milky scatter along the cracks, a thin
        // shadow on their far side, and the fracture face itself, glinting as it faces the light
        // Even in the dark the cracks stay bright threads, as light carries along inside the glass
        color *= 1.0 + shardLight;
        color = mix(color, color * 0.85 + vec3(0.3 * light + 0.06), halo * 0.14);
        color += vec3(0.95, 0.96, 1.0) * halo * (0.04 + 0.05 * light);
        color *= 1.0 - shade * 0.5;
        vec3 face = color * 0.2 + vec3(0.96, 0.98, 1.0) * (0.55 + 0.45 * light) * mix(0.55, 1.15, glint);
        color = mix(color, face, clamp(line, 0.0, 1.0) * 0.92);
    } else {
        color *= 1.0 - halo * 0.08;
        vec3 crack = color * 0.45 + vec3(0.62 * light + 0.12);
        color = mix(color, crack, clamp(line, 0.0, 1.0) * 0.6);
    }

    // The broken edge of a lens worn through: a thick fracture face, bright where it meets the light
    // What is left of it is crazed and milky with stress, so it stands apart from the hole
    if (remnant > 0.0) {
        float craze = valueNoise(p * 30.0 + Glass.z) * 0.5 + valueNoise(p * 75.0) * 0.5;
        color = mix(color, scene(pos, 2.5) * 0.7 + vec3(0.8, 0.86, 0.9) * (0.12 + 0.3 * light), remnant * (0.35 + 0.2 * craze));
    }
    if (breakEdge > 0.0) {
        vec3 edgeFace = color * 0.25 + vec3(0.88, 0.96, 0.94) * (0.45 + 0.55 * light);
        color = mix(color, edgeFace, breakEdge * 0.9);
    }

    // Coating
    color *= mix(vec3(1.0), Tint.rgb, Tint.a * glassMask);

    // Edge transmittance: light near the rim crosses the glass at a glancing angle and more is lost.
    float rimAngle = min(rho, 1.0);
    float cosine = sqrt(1.0 - 0.81 * rimAngle * rimAngle);
    float fresnel = pow(1.0 - cosine, 5.0);
    if (lensOn) {
        color *= max(1.0 - (0.4 * pow(band, 1.5) + 2.0 * fresnel) * glassMask, 0.0);
    }

    vec3 reflection = vec3(0.0);
    float glint = 0.0;
    // A gas mask sits too close to the face to catch reflections
    if (Optics.x > 0.0 && !frameless) {
        // Pixel style works them out once per pixel of the frames' grid, in flat steps
        bool pix = pixelStyle(PX_REFLECTIONS);
        vec2 rn = pix ? snapped(p) / vec2(aspect, 1.0) : n;
        float rr = length(rn);
        float rf = pix ? pow(1.0 - sqrt(1.0 - 0.81 * min(rr, 1.0) * min(rr, 1.0)), 5.0) : fresnel;
        // Anti-reflective coatings reflect a faint green to violet sheen, strongest at a glancing angle.
        float hue = smoothstep(-0.6, 0.9, rn.x * 0.6 + rn.y * 0.8 + rr * 0.4);
        if (pix) hue = stepped(hue);
        vec3 coating = mix(vec3(0.25, 0.85, 0.50), vec3(0.65, 0.35, 1.00), hue);
        reflection += coating * (0.004 + rf * 0.6 + band * 0.03);

        // A soft window highlight high on the left and a fainter one low on the right, drifting as the
        // head turns, as reflections of something behind the wearer would.
        vec2 drift = Optics.zw;
        vec2 h = rn - vec2(-0.58, 0.62) - drift;
        vec2 along = vec2(h.x + h.y, h.y - h.x) * 0.70710678;
        glint = exp(-(along.x * along.x * 6.0 + along.y * along.y * 55.0));
        vec2 h2 = rn - vec2(0.62, -0.55) + drift * 0.6;
        float glint2 = exp(-dot(h2, h2) * 40.0);
        // A hairline where the glass's edge catches light, along the upper left of the rim.
        float arcDistance = ((pix ? rimAt(snapped(p)) : rim) - 0.03) * 60.0;
        float arc = frameless ? 0.0 : exp(-arcDistance * arcDistance) * smoothstep(-0.2, 0.8, dot(rn, vec2(-0.6, 0.8)));
        if (pix) {
            glint = stepped(glint);
            glint2 = stepped(glint2);
            arc = stepped(arc);
        }

        reflection += vec3(0.80, 0.90, 1.00) * glint * 0.14
                + vec3(0.85, 0.80, 1.00) * glint2 * 0.05
                + vec3(0.75, 0.90, 1.00) * arc * 0.08;
        reflection *= Optics.x * light;
    }

    if (Optics.y > 0.0) {
        // Fixed to the glass, so they stay put as the view moves. Pixel style: a pixel of the frames' grid at a
        // time, as flat blots
        bool pix = pixelStyle(PX_SMUDGES);
        vec2 m = pix ? snapped(p) : p;
        // On a gas mask the grime sits only round the edge of the lens, where the face and the rubber
        // leave it, and a little less of it; the middle stays clean
        float dirtMask = glassMask;
        if (frameless) {
            float r = length(n * vec2(0.97, 1.0) + vec2(0.0, 0.06));
            dirtMask *= smoothstep(0.55, 0.9, r) * 0.7;
        }
        float smudge = valueNoise(m * 2.2 + vec2(3.7, 1.3)) * 0.6 + valueNoise(m * 5.3 - vec2(2.1, 4.4)) * 0.4;
        smudge = smoothstep(0.45, 0.8, smudge);
        if (pix) {
            smudge = stepped(smudge);
        } else {
            // Fingerprint-like streaks: fine ridges inside the smudges.
            float ridges = 0.5 + 0.5 * sin((m.x * 0.8 + m.y * 0.6 + valueNoise(m * 3.0) * 0.6) * 90.0);
            smudge *= 0.75 + 0.25 * ridges;
        }

        // Dust is out of focus this close to the eye: soft blobs with a faintly brighter rim.
        vec2 cellPos = m * 7.0;
        vec2 dustCell = floor(cellPos);
        vec2 pick = hash22(dustCell + 17.0 + Glass.z);
        float dust = 0.0;
        if (pick.x > 0.8) {
            vec2 centre = dustCell + 0.35 + 0.3 * hash22(dustCell + 53.0);
            float size = mix(0.12, 0.34, pick.y);
            float d = length(cellPos - centre) / size;
            dust = pix ? step(d, 0.8) : (1.0 - smoothstep(0.55, 1.0, d)) * (0.75 + 0.25 * smoothstep(0.3, 0.8, d));
        }

        // Smudges veil the image and lower its contrast; dust blocks a little. Both catch the light most
        // where the highlight falls.
        float veil = smudge * 0.45 * Optics.y * dirtMask;
        color = mix(color, color * 0.86 + ambient * 0.12 + 0.01, min(veil, 1.0));
        color *= 1.0 - min(dust * 0.1 * Optics.y * dirtMask, 0.9);
        if (frameless) {
            // Right up against the eye, a mask's grime round the edge: dried drops and specks, dark against
            // a dark room and lit up when bright light comes through them
            vec2 sq = p * 15.0;
            vec2 sc = floor(sq);
            vec2 sh = hash22(sc + Glass.z * 3.0 + 7.0);
            float specks = 0.0;
            if (sh.x > 0.6) {
                vec2 c = sc + 0.25 + 0.5 * hash22(sc + 29.0);
                // Out of focus this close to the eye: soft blots, not sharp dots
                float d = length(sq - c) / mix(0.08, 0.3, sh.y * sh.y);
                // A dried drop leaves its ring darker than its middle
                specks = pix ? step(d, 0.7) * 0.8
                        : (1.0 - smoothstep(0.35, 1.0, d)) * (0.5 + 0.5 * smoothstep(0.2, 0.8, d));
            }
            float grime = clamp((specks * 0.9 + smudge * 0.5) * (0.6 + Optics.y), 0.0, 1.0) * dirtMask;
            vec3 behind = scene(pos, 4.0);
            float lit = smoothstep(0.45, 0.95, luma(behind));
            color = mix(color, color * 0.62, grime * 0.5 * (1.0 - lit));
            color += behind * grime * lit * 0.3;
        } else {
            reflection += vec3(0.90, 0.95, 1.00) * (smudge * 0.03 + dust * 0.035) * Optics.y
                    * light * (0.3 + 1.6 * glint);
        }
    }

    color *= 1.0 - maskEdge * 0.85;

    // Screen blend: reflections add light without ever clipping a bright image.
    reflection = clamp(reflection * glassMask, 0.0, 1.0);
    vec3 glass = 1.0 - (1.0 - max(color, 0.0)) * (1.0 - reflection);

    vec3 outColor = mix(glass, frame.rgb, frameAlpha);
    fragColor = vec4(outColor, 1.0);
}
