// crt-royale for MAME bgfx -- generated from the libretro slang version
// original (c) 2014 TroggleMonkey, GPL v2 or later
$input a_position, a_texcoord0
$output v_p02_tex_uv, v_p02_blur_dxdy, v_p02_uv_scanline_step, v_p02_estimated_viewport_size_x, v_p02_texture_size_inv, v_p02_tex_uv_to_pixel_scale
#include "common.sh"

#define TexCoord a_texcoord0

uniform vec4 rp_geom_aspect_ratio_x;
uniform vec4 rp_geom_aspect_ratio_y;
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


#define bloom_approx_filter_static (2.0)
#define bloom_approx_filter (bloom_approx_filter_static)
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
    vec2 blur_dxdy;
    vec2 uv_scanline_step;
    float estimated_viewport_size_x;
    vec2 texture_size_inv;
    vec2 tex_uv_to_pixel_scale;

   gl_Position = mul(u_modelViewProj, vec4(a_position.xyz, 1.0));
   vec2 vTexCoord = TexCoord;
    vec2 video_uv = vTexCoord * RP_SourceSize.xy/RP_SourceSize.xy;
    tex_uv = video_uv * RP_SourceSize.xy /
        RP_SourceSize.xy;
    estimated_viewport_size_x =
        RP_SourceSize.xy.y * rp_geom_aspect_ratio_x.x/rp_geom_aspect_ratio_y.x;
    vec2 dxdy_min_scale = RP_SourceSize.xy/RP_OutputSize.xy;
    texture_size_inv = rp_v2(1.0)/RP_SourceSize.xy;
    if(bloom_approx_filter > 1.5)
    {
        vec2 dxdy_scale = max(dxdy_min_scale, rp_v2(1.0));
        blur_dxdy = dxdy_scale * texture_size_inv;
    }
    else
    {
        vec2 dxdy_scale = dxdy_min_scale;
        blur_dxdy = dxdy_scale * texture_size_inv;
    }
    tex_uv_to_pixel_scale = RP_OutputSize.xy *
        RP_SourceSize.xy / RP_SourceSize.xy;
    vec2 orig_video_size = RP_SourceSize.xy;
    float y_step = 1.0 + float(is_interlaced(orig_video_size.y));
    vec2 il_step_multiple = vec2(1.0, y_step);
    uv_scanline_step = il_step_multiple / RP_SourceSize.xy;
    v_p02_tex_uv = tex_uv;
    v_p02_blur_dxdy = blur_dxdy;
    v_p02_uv_scanline_step = uv_scanline_step;
    v_p02_estimated_viewport_size_x = estimated_viewport_size_x;
    v_p02_texture_size_inv = texture_size_inv;
    v_p02_tex_uv_to_pixel_scale = tex_uv_to_pixel_scale;
}

