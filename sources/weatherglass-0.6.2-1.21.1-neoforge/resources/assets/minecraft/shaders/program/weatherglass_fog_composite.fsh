#version 150

// The picture behind glass fogged on the room's side: the blurred picture where the mask says (its alpha: how strong the fog
// is), the sharp one everywhere else. Small bright things (snowflakes, rain, sparks) stay seen through the fog: what the sharp
// picture has brighter than the blurred one is put back, softened.

uniform sampler2D DiffuseSampler;
uniform sampler2D BlurSampler;
uniform sampler2D MaskSampler;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec4 base = texture(DiffuseSampler, texCoord);
    float mask = texture(MaskSampler, texCoord).a;
    vec3 blurred = texture(BlurSampler, texCoord).rgb;
    vec3 bright = max(base.rgb - blurred - vec3(0.04), vec3(0.0));
    vec3 seen = blurred + bright * 0.8;
    fragColor = vec4(mix(base.rgb, seen, mask), 1.0);
}
