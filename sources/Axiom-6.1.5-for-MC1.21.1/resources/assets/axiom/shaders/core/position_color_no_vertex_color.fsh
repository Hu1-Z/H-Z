#version 330
#extension GL_ARB_separate_shader_objects : require

//#if MC>=260300
//$$ #include <minecraft:dynamictransforms.glsl>
//#elseif MC>=12106
//$$ #moj_import <minecraft:dynamictransforms.glsl>
//#else
uniform vec4 ColorModulator;
//#endif

layout(location = 0) out vec4 fragColor;

void main() {
    fragColor = ColorModulator;
}
