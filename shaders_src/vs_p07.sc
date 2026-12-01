// crt-royale for MAME bgfx -- generated from the libretro slang version
// original (c) 2014 TroggleMonkey, GPL v2 or later
$input a_position, a_texcoord0
$output v_p07_video_uv, v_p07_scanline_tex_uv, v_p07_blur3x3_tex_uv, v_p07_halation_tex_uv, v_p07_scanline_texture_size_inv, v_p07_mask_tile_start_uv_and_size, v_p07_mask_tiles_per_screen
#include "common.sh"

#define TexCoord a_texcoord0

uniform vec4 rp_mask_num_triads_desired;
uniform vec4 rp_mask_sample_mode_desired;
uniform vec4 rp_mask_specify_num_triads;
uniform vec4 rp_mask_triad_size_desired;
uniform vec4 u_tex_size0;
uniform vec4 u_tex_size4;
uniform vec4 u_tex_size5;
uniform vec4 u_tex_size6;
uniform vec4 u_tex_size7;

#define RP_MASKSZ max(floor(u_viewRect.zw * 0.0625), vec2(1.0, 1.0))
#define RP_BLOOM_APPROXSize vec4(u_tex_size5.xy, 1.0/u_tex_size5.xy)
#define RP_HALATION_BLURSize vec4(u_tex_size6.xy, 1.0/u_tex_size6.xy)
#define RP_MASK_RESIZESize vec4(RP_MASKSZ, 1.0/RP_MASKSZ)
#define RP_OutputSize vec4(u_viewRect.zw, 1.0/u_viewRect.zw)
#define RP_SourceSize vec4(u_tex_size0.xy, 1.0/u_tex_size0.xy)
#define RP_VERTICAL_SCANLINESSize vec4(u_tex_size4.xy, 1.0/u_tex_size4.xy)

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
#define mask_texture_small_size (vec2(64.0, 64.0))
#define mask_texture_large_size (vec2(512.0, 512.0))
#define mask_triads_per_tile (8.0)
#define mask_resize_src_lut_size (mask_texture_small_size)
#define mask_resize_num_tiles (1.0 + 1.0)
#define mask_start_texels (0.0)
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

vec4 get_mask_sampling_parameters( vec2 mask_resize_texture_size,
    vec2 mask_resize_video_size, vec2 true_viewport_size,
    out vec2 mask_tiles_per_screen)
{
    float mask_sample_mode = get_mask_sample_mode();
    vec2 mask_resize_tile_size = get_resized_mask_tile_size(
        true_viewport_size, mask_resize_video_size, false);
    if(mask_sample_mode < 0.5)
    {
        vec2 mask_tile_uv_size = mask_resize_tile_size /
            mask_resize_texture_size;
        vec2 skipped_tiles = mask_start_texels/mask_resize_tile_size;
        vec2 mask_tile_start_uv = skipped_tiles * mask_tile_uv_size;
        mask_tiles_per_screen = true_viewport_size / mask_resize_tile_size;
        return vec4(mask_tile_start_uv, mask_tile_uv_size);
    }
    else
    {
        vec2 mask_tile_uv_size = rp_v2(1.0);
        vec2 mask_tile_start_uv = rp_v2(0.0);
        if(mask_sample_mode > 1.5)
        {
            mask_tiles_per_screen = true_viewport_size/mask_texture_large_size;
        }
        else
        {
            mask_tiles_per_screen = true_viewport_size / mask_resize_tile_size;
        }
        return vec4(mask_tile_start_uv, mask_tile_uv_size);
    }
}

void main()
{    vec2 video_uv;
    vec2 scanline_tex_uv;
    vec2 blur3x3_tex_uv;
    vec2 halation_tex_uv;
    vec2 scanline_texture_size_inv;
    vec4 mask_tile_start_uv_and_size;
    vec2 mask_tiles_per_screen;

   gl_Position = mul(u_modelViewProj, vec4(a_position.xyz, 1.0));
   vec2 tex_uv = TexCoord;
    video_uv = tex_uv * RP_SourceSize.xy/RP_SourceSize.xy;
    scanline_texture_size_inv =
        vec2(1.0, 1.0)/RP_VERTICAL_SCANLINESSize.xy;
    scanline_tex_uv = video_uv * RP_VERTICAL_SCANLINESSize.xy *
        scanline_texture_size_inv;
    blur3x3_tex_uv = video_uv * RP_BLOOM_APPROXSize.xy /
        RP_BLOOM_APPROXSize.xy;
    halation_tex_uv = video_uv * RP_HALATION_BLURSize.xy /
        RP_HALATION_BLURSize.xy;
        float mask_sample_mode = get_mask_sample_mode();
        vec2 mask_resize_texture_size = mask_sample_mode < 0.5 ?
            RP_MASK_RESIZESize.xy : mask_texture_large_size;
        vec2 mask_resize_video_size = mask_sample_mode < 0.5 ?
            RP_MASK_RESIZESize.xy : mask_texture_large_size;
    mask_tile_start_uv_and_size = get_mask_sampling_parameters(
        mask_resize_texture_size, mask_resize_video_size, RP_OutputSize.xy,
        mask_tiles_per_screen);
    v_p07_video_uv = video_uv;
    v_p07_scanline_tex_uv = scanline_tex_uv;
    v_p07_blur3x3_tex_uv = blur3x3_tex_uv;
    v_p07_halation_tex_uv = halation_tex_uv;
    v_p07_scanline_texture_size_inv = scanline_texture_size_inv;
    v_p07_mask_tile_start_uv_and_size = mask_tile_start_uv_and_size;
    v_p07_mask_tiles_per_screen = mask_tiles_per_screen;
}

