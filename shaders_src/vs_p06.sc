// crt-royale for MAME bgfx -- generated from the libretro slang version
// original (c) 2014 TroggleMonkey, GPL v2 or later
$input a_position, a_texcoord0
$output v_p06_src_tex_uv_wrap, v_p06_tile_uv_wrap, v_p06_resize_magnification_scale, v_p06_src_dxdy, v_p06_tile_size_uv, v_p06_input_tiles_per_texture
#include "common.sh"

#define TexCoord a_texcoord0

uniform vec4 rp_mask_num_triads_desired;
uniform vec4 rp_mask_sample_mode_desired;
uniform vec4 rp_mask_specify_num_triads;
uniform vec4 rp_mask_triad_size_desired;
uniform vec4 u_tex_size0;

#define RP_MASKSZ max(floor(u_viewRect.zw * 0.0625), vec2(1.0, 1.0))
#define RP_OutputSize vec4(RP_MASKSZ, 1.0/RP_MASKSZ)
#define RP_SourceSize vec4(64.0, RP_MASKSZ.y, 1.0/64.0, 1.0/RP_MASKSZ.y)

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


#define mask_min_allowed_triad_size (2.0)
#define mask_resize_viewport_scale (vec2(0.0625, 0.0625))
#define mask_texture_small_size (vec2(64.0, 64.0))
#define mask_triads_per_tile (8.0)
#define mask_resize_src_lut_size (mask_texture_small_size)
#define mask_resize_num_tiles (1.0 + 1.0)
#define mask_min_allowed_tile_size (ceil( mask_min_allowed_triad_size * mask_triads_per_tile))
float get_mask_sample_mode()
{
            return rp_mask_sample_mode_desired.x;
}

vec2 get_resized_mask_tile_size( vec2 estimated_viewport_size,
    vec2 estimated_mask_resize_output_size,
    bool solemnly_swear_same_inputs_for_every_pass)
{
    float tile_aspect_ratio_inv =
        mask_resize_src_lut_size.y/mask_resize_src_lut_size.x;
    float tile_aspect_ratio = 1.0/tile_aspect_ratio_inv;
    vec2 tile_aspect = vec2(1.0, tile_aspect_ratio_inv);
    float desired_tile_size_x = mask_triads_per_tile * mix(rp_mask_triad_size_desired.x,estimated_viewport_size.x / rp_mask_num_triads_desired.x,rp_mask_specify_num_triads.x);
    if(get_mask_sample_mode() > 0.5)
    {
        return desired_tile_size_x * tile_aspect;
    }
    float temp_tile_size_x =
        min(desired_tile_size_x, mask_resize_src_lut_size.x);
    vec2 temp_tile_size = temp_tile_size_x * tile_aspect;
    vec2 min_tile_size =
        mask_min_allowed_tile_size * tile_aspect;
    vec2 max_tile_size =
        estimated_mask_resize_output_size / mask_resize_num_tiles;
    vec2 clamped_tile_size =
        clamp(temp_tile_size, min_tile_size, max_tile_size);
    float x_tile_size_from_y =
        clamped_tile_size.y * tile_aspect_ratio;
    float y_tile_size_from_x = mix(clamped_tile_size.y,clamped_tile_size.x * tile_aspect_ratio_inv,float(solemnly_swear_same_inputs_for_every_pass));
    vec2 reclamped_tile_size = vec2(
        min(clamped_tile_size.x, x_tile_size_from_y),
        min(clamped_tile_size.y, y_tile_size_from_x));
    vec2 final_resized_tile_size =
        floor(reclamped_tile_size + rp_v2((max(abs(0.0), 0.0000152587890625))));
    return final_resized_tile_size;
}

void main()
{    vec2 src_tex_uv_wrap;
    vec2 tile_uv_wrap;
    vec2 resize_magnification_scale;
    vec2 src_dxdy;
    vec2 tile_size_uv;
    vec2 input_tiles_per_texture;

   gl_Position = mul(u_modelViewProj, vec4(a_position.xyz, 1.0));
   vec2 tex_uv = TexCoord.xy;
    vec2 estimated_viewport_size =
        RP_OutputSize.xy / mask_resize_viewport_scale;
    vec2 mask_resize_tile_size = get_resized_mask_tile_size(
        estimated_viewport_size, RP_OutputSize.xy, false);
    vec2 output_tiles_this_pass = RP_OutputSize.xy / mask_resize_tile_size;
    vec2 output_video_uv = tex_uv * RP_SourceSize.xy / RP_SourceSize.xy;
    tile_uv_wrap = output_video_uv * output_tiles_this_pass;
    vec2 input_tile_size = vec2(min(
        mask_resize_src_lut_size.x, RP_SourceSize.xy.x), mask_resize_tile_size.y);
    tile_size_uv = input_tile_size / RP_SourceSize.xy;
    input_tiles_per_texture = RP_SourceSize.xy / input_tile_size;
    src_tex_uv_wrap = tile_uv_wrap * tile_size_uv;
    resize_magnification_scale = mask_resize_tile_size / input_tile_size;
    src_dxdy = vec2(1.0/RP_SourceSize.xy.x, 0.0);
    v_p06_src_tex_uv_wrap = src_tex_uv_wrap;
    v_p06_tile_uv_wrap = tile_uv_wrap;
    v_p06_resize_magnification_scale = resize_magnification_scale;
    v_p06_src_dxdy = src_dxdy;
    v_p06_tile_size_uv = tile_size_uv;
    v_p06_input_tiles_per_texture = input_tiles_per_texture;
}

