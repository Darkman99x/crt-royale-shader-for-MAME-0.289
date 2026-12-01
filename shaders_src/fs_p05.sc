// crt-royale for MAME bgfx -- generated from the libretro slang version
// original (c) 2014 TroggleMonkey, GPL v2 or later
$input v_p05_src_tex_uv_wrap, v_p05_resize_magnification_scale
#include "common.sh"

#define FragColor gl_FragColor

uniform vec4 rp_mask_sample_mode_desired;
uniform vec4 rp_mask_type;
SAMPLER2D(mask_grille_texture_small, 1);
SAMPLER2D(mask_slot_texture_small, 2);
SAMPLER2D(mask_shadow_texture_small, 3);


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


#define mask_sinc_lobes (3.0)
#define mask_min_allowed_triad_size (2.0)
#define mask_texture_small_size (vec2(64.0, 64.0))
#define mask_triads_per_tile (8.0)
#define mask_resize_src_lut_size (mask_texture_small_size)
#define mask_resize_num_tiles (1.0 + 1.0)
#define pi (3.141592653589)
#define under_half (0.4995)
#define mask_min_allowed_tile_size (ceil( mask_min_allowed_triad_size * mask_triads_per_tile))
#define mask_min_expected_tile_size (mask_min_allowed_tile_size)
#define pi_over_lobes (pi/mask_sinc_lobes)
#define max_sinc_resize_samples_float (2.0 * mask_sinc_lobes * mask_resize_src_lut_size.x/mask_min_expected_tile_size)
#define max_sinc_resize_samples_m4 (ceil( max_sinc_resize_samples_float * 0.25) * 4.0)
float get_mask_sample_mode()
{
            return rp_mask_sample_mode_desired.x;
}

vec2 get_first_texel_tile_uv_and_dist( vec2 tex_uv,
    vec2 tex_size, float dr,
    float input_tiles_per_texture_r, float samples,
    bool vertical)
{
    vec2 curr_texel = tex_uv * tex_size;
    vec2 prev_texel =
        floor(curr_texel - rp_v2(under_half)) + rp_v2(0.5);
    vec2 first_texel = prev_texel - rp_v2(samples/2.0 - 1.0);
    vec2 first_texel_uv_wrap_2D = first_texel * dr;
    vec2 first_texel_dist_2D = curr_texel - first_texel;
    vec2 first_texel_tile_uv_wrap_2D =
        first_texel_uv_wrap_2D * input_tiles_per_texture_r;
    vec2 coord_negative =
        vec2((first_texel_tile_uv_wrap_2D.x < 0.),(first_texel_tile_uv_wrap_2D.y < 0.));
    vec2 first_texel_tile_uv_2D =
        (fract(first_texel_tile_uv_wrap_2D)) + coord_negative;
    vec2 tile_u_and_dist =
        vec2(first_texel_tile_uv_2D.x, first_texel_dist_2D.x);
    vec2 tile_v_and_dist =
        vec2(first_texel_tile_uv_2D.y, first_texel_dist_2D.y);
    return vertical ? tile_v_and_dist : tile_u_and_dist;
}

vec4 tex2Dlod0try( sampler2D tex, vec2 tex_uv)
{
            return texture2DLod(tex, tex_uv, 0.0);
}

vec3 downsample_vertical_sinc_tiled( sampler2D tex,
    vec2 tex_uv, vec2 tex_size, float dr,
    float magnification_scale, float tile_size_uv_r)
{
        int samples = int(max_sinc_resize_samples_m4);
    float input_tiles_per_texture_r = 1.0/tile_size_uv_r;
    vec2 first_texel_tile_r_and_dist = get_first_texel_tile_uv_and_dist(
        tex_uv, tex_size, dr, input_tiles_per_texture_r, samples, true);
    vec4 first_texel_tile_uv_rrrr = first_texel_tile_r_and_dist.xxxx;
    vec4 first_dist_unscaled = first_texel_tile_r_and_dist.yyyy;
    float tile_dr = dr * input_tiles_per_texture_r;
    int i_base = 0;
    vec4 weight_sum = rp_v4(0.0);
    vec3 pixel_color = rp_v3(0.0);
    int i_step = 4;
        for(int i = 0; i < samples; i += i_step)
        {
            vec4 true_i = rp_v4(i_base + i) + vec4(0.0, 1.0, 2.0, 3.0); vec4 tile_uv_r = (fract(first_texel_tile_uv_rrrr + true_i * tile_dr)); vec4 tex_uv_r = tile_uv_r * tile_size_uv_r;; vec3 new_sample0 = tex2Dlod0try(tex, vec2(tex_uv.x, tex_uv_r.x)).rgb; vec3 new_sample1 = tex2Dlod0try(tex, vec2(tex_uv.x, tex_uv_r.y)).rgb; vec3 new_sample2 = tex2Dlod0try(tex, vec2(tex_uv.x, tex_uv_r.z)).rgb; vec3 new_sample3 = tex2Dlod0try(tex, vec2(tex_uv.x, tex_uv_r.w)).rgb; vec4 dist = magnification_scale * abs(first_dist_unscaled - true_i); vec4 pi_dist = pi * dist; vec4 pi_dist_over_lobes = pi_over_lobes * dist; vec4 weights = min(sin(pi_dist) * sin(pi_dist_over_lobes) / (pi_dist*pi_dist_over_lobes), rp_v4(1.0));; pixel_color += new_sample0 * weights.xxx; pixel_color += new_sample1 * weights.yyy; pixel_color += new_sample2 * weights.zzz; pixel_color += new_sample3 * weights.www; weight_sum += weights;;;
        }
    vec2 weight_sum_reduce = weight_sum.xy + weight_sum.zw;
    vec3 scalar_weight_sum = rp_v3(weight_sum_reduce.x +
        weight_sum_reduce.y);
    return (pixel_color/scalar_weight_sum);
}

void main()
{    vec2 src_tex_uv_wrap = v_p05_src_tex_uv_wrap;
    vec2 resize_magnification_scale = v_p05_resize_magnification_scale;

        vec2 tile_uv_wrap = src_tex_uv_wrap;
        if(get_mask_sample_mode() < 0.5 &&
            tile_uv_wrap.y <= mask_resize_num_tiles)
        {
            float src_dy = 1.0/mask_resize_src_lut_size.y;
            vec2 src_tex_uv = (fract(src_tex_uv_wrap));
            vec3 pixel_color;
    if(rp_mask_type.x < 0.5)
    {
     pixel_color = downsample_vertical_sinc_tiled(
      mask_grille_texture_small, src_tex_uv, mask_resize_src_lut_size,
      src_dy, resize_magnification_scale.y, 1.0);
    }
    else if(rp_mask_type.x < 1.5)
    {
     pixel_color = downsample_vertical_sinc_tiled(
      mask_slot_texture_small, src_tex_uv, mask_resize_src_lut_size,
      src_dy, resize_magnification_scale.y, 1.0);
    }
    else
    {
     pixel_color = downsample_vertical_sinc_tiled(
      mask_shadow_texture_small, src_tex_uv, mask_resize_src_lut_size,
      src_dy, resize_magnification_scale.y, 1.0);
    }
            FragColor = vec4(pixel_color, 1.0);
        }
        else
        {
            discard;
        }
}

