#version 330
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D Sampler0;

//#if MC>=12106
//$$ layout(std140) uniform MinBrightnessUBO {
//$$     float MinBrightness;
//$$ };
//#else
uniform float MinBrightness;
//#endif

layout(location = 0) in vec2 texCoord;

layout(location = 0) out vec4 fragColor;

void main() {
    vec4 color = texture(Sampler0, texCoord);

    fragColor = vec4(
        color.r * (1 - MinBrightness) + MinBrightness,
        color.g * (1 - MinBrightness) + MinBrightness,
        color.b * (1 - MinBrightness) + MinBrightness,
        color.a
    );
}
