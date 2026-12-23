#version 330
#extension GL_ARB_separate_shader_objects : require

layout(location = 0) in vec3 Position;

//#if MC>=260300
//$$ #include <minecraft:dynamictransforms.glsl>
//$$ #include <minecraft:projection.glsl>
//#elseif MC>=12106
//$$ #moj_import <minecraft:dynamictransforms.glsl>
//$$ #moj_import <minecraft:projection.glsl>
//#else
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
//#endif

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
}
