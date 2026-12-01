// crt-royale for MAME bgfx -- generated from the libretro slang version
// original (c) 2014 TroggleMonkey, GPL v2 or later
$input a_position, a_texcoord0
$output v_p01_tex_uv, v_p01_uv_step, v_p01_il_step_multiple, v_p01_pixel_height_in_scanlines
#include "common.sh"

#define TexCoord a_texcoord0

uniform vec4 rp_interlace_1080i;
uniform vec4 rp_interlace_detect_toggle;
uniform vec4 u_tex_size0;

#define RP_OutputSize vec4(u_viewRect.zw, 1.0/u_viewRect.zw)
#define RP_SourceSize vec4(u_tex_size0.xy, 1.0/u_tex_size0.xy)

// ---- crt-royale helper shims for bgfx ----
#if BGFX_SHADER_LANGUAGE_GLSL
#define RP_STATIC
#else
#define RP_STATIC static
#endif
vec2 rp_v2(float x){ return vec2(x, x); }
vec2 rp_v2(vec2 x){ return x; }
vec3 rp_v3(float x){ return vec3(x, x, x); }
vec3 rp_v3(vec3 x){ return x; }
vec4 rp_v4(float x){ return vec4(x, x, x, x); }
vec4 rp_v4(vec4 x){ return x; }
#if !BGFX_SHADER_LANGUAGE_GLSL
float rp_round(float x){ return round(x); }
vec2  rp_round(vec2 x) { return round(x); }
vec3  rp_round(vec3 x) { return round(x); }
vec4  rp_round(vec4 x) { return round(x); }
float rp_modf(float x, out float ip){ return modf(x, ip); }
#else
float rp_round(float x){ return floor(x + 0.5); }
vec2  rp_round(vec2 x) { return floor(x + vec2(0.5, 0.5)); }
vec3  rp_round(vec3 x) { return floor(x + vec3(0.5, 0.5, 0.5)); }
vec4  rp_round(vec4 x) { return floor(x + vec4(0.5, 0.5, 0.5, 0.5)); }
float rp_modf(float x, out float ip){ ip = (x < 0.0) ? ceil(x) : floor(x); return x - ip; }
#endif
float rp_pow(float a, float b){ return pow(a, b); }
vec2  rp_pow(vec2 a, vec2 b){ return pow(a, b); }
vec2  rp_pow(vec2 a, float b){ return pow(a, vec2(b, b)); }
vec3  rp_pow(vec3 a, vec3 b){ return pow(a, b); }
vec3  rp_pow(vec3 a, float b){ return pow(a, vec3(b, b, b)); }
vec4  rp_pow(vec4 a, vec4 b){ return pow(a, b); }
vec4  rp_pow(vec4 a, float b){ return pow(a, vec4(b, b, b, b)); }
float rsq(float x){ return 1.0/sqrt(x); }
vec2  rsq(vec2 x) { return vec2(1.0,1.0)/sqrt(x); }
vec3  rsq(vec3 x) { return vec3(1.0,1.0,1.0)/sqrt(x); }
vec4  rsq(vec4 x) { return vec4(1.0,1.0,1.0,1.0)/sqrt(x); }


#define interlace_detect (bool(rp_interlace_detect_toggle.x))
bool is_interlaced(float num_lines)
{
    if(interlace_detect)
    {
        bool sd_interlace = ((num_lines > 288.5) && (num_lines < 576.5));
        bool hd_interlace = bool(rp_interlace_1080i.x) ?
            ((num_lines > 1079.5) && (num_lines < 1080.5)) :
            false;
        return (sd_interlace || hd_interlace);
    }
    else
    {
        return false;
    }
}

void main()
{    vec2 tex_uv;
    vec2 uv_step;
    vec2 il_step_multiple;
    float pixel_height_in_scanlines;

   gl_Position = mul(u_modelViewProj, vec4(a_position.xyz, 1.0));
   tex_uv = TexCoord * 1.00001;
    vec2 video_size_ = RP_SourceSize.xy.xy;
    float y_step = 1.0 + float(is_interlaced(video_size_.y));
    il_step_multiple = vec2(1.0, y_step);
    uv_step = il_step_multiple / RP_SourceSize.xy;
    float ph = (video_size_.y / RP_OutputSize.xy.y) /
        il_step_multiple.y;
    pixel_height_in_scanlines = ph;
    v_p01_tex_uv = tex_uv;
    v_p01_uv_step = uv_step;
    v_p01_il_step_multiple = il_step_multiple;
    v_p01_pixel_height_in_scanlines = pixel_height_in_scanlines;
}

