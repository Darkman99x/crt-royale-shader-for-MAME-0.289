// crt-royale for MAME bgfx -- generated from the libretro slang version
// original (c) 2014 TroggleMonkey, GPL v2 or later
$input a_position, a_texcoord0
$output v_p11_tex_uv, v_p11_video_and_texture_size_inv, v_p11_output_size_inv, v_p11_eye_pos_local, v_p11_geom_aspect_and_overscan, v_p11_global_to_local_row0, v_p11_global_to_local_row1, v_p11_global_to_local_row2
#include "common.sh"

#define TexCoord a_texcoord0

uniform vec4 rp_geom_mode_runtime;
uniform vec4 rp_geom_overscan_x;
uniform vec4 rp_geom_overscan_y;
uniform vec4 rp_geom_radius;
uniform vec4 rp_geom_tilt_angle_x;
uniform vec4 rp_geom_tilt_angle_y;
uniform vec4 rp_geom_view_dist;
uniform vec4 u_tex_size0;
uniform vec4 u_quad_dims;

#define RP_QD ((u_quad_dims.x > 1.5 && u_quad_dims.y > 1.5) ? u_quad_dims.xy : u_viewRect.zw)
#define RP_OutputSize vec4(RP_QD, 1.0/RP_QD)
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

// ---- matrix emulation (GLSL column-major semantics, no native matrices) ----
struct M3 { vec3 c0; vec3 c1; vec3 c2; };
struct M2 { vec2 c0; vec2 c1; };
M3 m3(vec3 a, vec3 b, vec3 c){ M3 m; m.c0=a; m.c1=b; m.c2=c; return m; }
M3 m3(float a,float b,float c,float d,float e,float f,float g,float h,float i)
{ return m3(vec3(a,b,c), vec3(d,e,f), vec3(g,h,i)); }
vec3 v3m3(vec3 v, M3 m){ return vec3(dot(v,m.c0), dot(v,m.c1), dot(v,m.c2)); }
M3 m3m3(M3 a, M3 b)
{ return m3(a.c0*b.c0.x + a.c1*b.c0.y + a.c2*b.c0.z,
            a.c0*b.c1.x + a.c1*b.c1.y + a.c2*b.c1.z,
            a.c0*b.c2.x + a.c1*b.c2.y + a.c2*b.c2.z); }
M3 m3t(M3 m)
{ return m3(vec3(m.c0.x,m.c1.x,m.c2.x), vec3(m.c0.y,m.c1.y,m.c2.y), vec3(m.c0.z,m.c1.z,m.c2.z)); }
M2 m2(float a,float b,float c,float d){ M2 m; m.c0=vec2(a,b); m.c1=vec2(c,d); return m; }
vec2 v2m2(vec2 v, M2 m){ return vec2(dot(v,m.c0), dot(v,m.c1)); }
M2 m2scale(M2 m, float s){ return m2(m.c0.x*s, m.c0.y*s, m.c1.x*s, m.c1.y*s); }


#define geom_max_aspect_ratio (4.0/3.0)
vec2 get_aspect_vector( float geom_aspect_ratio)
{
    float geom_clamped_aspect_ratio =
        min(geom_aspect_ratio, geom_max_aspect_ratio);
    vec2 geom_aspect =
        normalize(vec2(geom_clamped_aspect_ratio, 1.0));
    return geom_aspect;
}

vec2 get_geom_overscan_vector()
{
    return vec2(rp_geom_overscan_x.x, rp_geom_overscan_y.x);
}

vec2 get_geom_tilt_angle_vector()
{
    return vec2(rp_geom_tilt_angle_x.x, rp_geom_tilt_angle_y.x);
}

vec3 cylinder_uv_to_xyz( vec2 video_uv, vec2 geom_aspect)
{
    vec2 square_uv = video_uv * geom_aspect;
    float arc_len = square_uv.x;
    float angle_from_image_center = arc_len / rp_geom_radius.x;
    float x_pos = sin(angle_from_image_center) * rp_geom_radius.x;
    float z_pos = cos(angle_from_image_center) * rp_geom_radius.x;
    vec3 intersection_pos_local = vec3(x_pos, -square_uv.y, z_pos);
    return intersection_pos_local;
}

vec3 sphere_uv_to_xyz( vec2 video_uv, vec2 geom_aspect)
{
    vec2 square_uv = video_uv * geom_aspect;
    vec2 square_uv_unit = normalize(square_uv);
    float arc_len = square_uv.y/square_uv_unit.y;
    float angle_from_image_center = arc_len / rp_geom_radius.x;
    float xy_dist_from_sphere_center =
        sin(angle_from_image_center) * rp_geom_radius.x;
    vec2 xy_pos = xy_dist_from_sphere_center * square_uv_unit;
    float z_pos = cos(angle_from_image_center) * rp_geom_radius.x;
    vec3 intersection_pos_local = vec3(xy_pos.x, -xy_pos.y, z_pos);
    return intersection_pos_local;
}

vec3 sphere_alt_uv_to_xyz( vec2 video_uv, vec2 geom_aspect)
{
    vec2 square_uv = video_uv * geom_aspect;
    vec2 arc_len = square_uv;
    vec2 angle_from_image_center = arc_len / rp_geom_radius.x;
    vec2 xy_pos = sin(angle_from_image_center) * rp_geom_radius.x;
    float z_pos = sqrt(rp_geom_radius.x*rp_geom_radius.x - dot(xy_pos, xy_pos));
    return vec3(xy_pos.x, -xy_pos.y, z_pos);
}

vec3 uv_to_xyz( vec2 uv, vec2 geom_aspect,
    float geom_mode)
{
    return geom_mode < 1.5 ? sphere_uv_to_xyz(uv, geom_aspect) :
        geom_mode < 2.5 ? sphere_alt_uv_to_xyz(uv, geom_aspect) :
        cylinder_uv_to_xyz(uv, geom_aspect);
}

vec3 get_ideal_global_eye_pos_for_points(vec3 eye_pos,
    vec2 geom_aspect, vec3 global_coords[9],
    int num_points)
{
    int max_centering_iters = 1;
    for(int iter = 0; iter < max_centering_iters; iter++)
    {
        vec3 eyespace_coords[9];
        for(int i = 0; i < num_points; i++)
        {
            eyespace_coords[i] = global_coords[i] - eye_pos;
        }
        float abs_radius = abs(rp_geom_radius.x);
        vec2 offset_dr_min = vec2(10.0 * abs_radius, 10.0 * abs_radius);
        vec2 offset_ul_max = vec2(-10.0 * abs_radius, -10.0 * abs_radius);
        for(int i = 0; i < num_points; i++)
        {
            vec2 flipy = vec2(1.0, -1.0);
            vec3 eyespace_xyz = eyespace_coords[i];
            vec2 offset_dr = eyespace_xyz.xy - rp_v2(-0.5) *
                (geom_aspect * -eyespace_xyz.z) / (rp_geom_view_dist.x * flipy);
            vec2 offset_ul = eyespace_xyz.xy - rp_v2(0.5) *
                (geom_aspect * -eyespace_xyz.z) / (rp_geom_view_dist.x * flipy);
            offset_dr_min = min(offset_dr_min, offset_dr);
            offset_ul_max = max(offset_ul_max, offset_ul);
        }
        vec2 center_offset = 0.5 * (offset_ul_max + offset_dr_min);
        eye_pos.xy += center_offset;
        for(int i = 0; i < num_points; i++)
        {
            eyespace_coords[i] = global_coords[i] - eye_pos;
        }
        float offset_z_max = -10.0 * rp_geom_radius.x * rp_geom_view_dist.x;
        for(int i = 0; i < num_points; i++)
        {
            vec3 eyespace_xyz_flipy = eyespace_coords[i] *
                vec3(1.0, -1.0, 1.0);
            vec4 offset_zzzz = eyespace_xyz_flipy.zzzz +
                (eyespace_xyz_flipy.xyxy * rp_geom_view_dist.x) /
                (vec4(-0.5, -0.5, 0.5, 0.5) * vec4(geom_aspect, geom_aspect));
            offset_z_max = (eyespace_xyz_flipy.x < 0.0) ?
                max(offset_z_max, offset_zzzz.x) : offset_z_max;
            offset_z_max = (eyespace_xyz_flipy.y < 0.0) ?
                max(offset_z_max, offset_zzzz.y) : offset_z_max;
            offset_z_max = (eyespace_xyz_flipy.x > 0.0) ?
                max(offset_z_max, offset_zzzz.z) : offset_z_max;
            offset_z_max = (eyespace_xyz_flipy.y > 0.0) ?
                max(offset_z_max, offset_zzzz.w) : offset_z_max;
            offset_z_max = max(offset_z_max, eyespace_xyz_flipy.z);
        }
        eye_pos.z += offset_z_max;
    }
    return eye_pos;
}

vec3 get_ideal_global_eye_pos( M3 local_to_global,
    vec2 geom_aspect, float geom_mode)
{
    vec3 high_view = vec3(0.0, geom_aspect.y, -rp_geom_view_dist.x);
    vec3 low_view = high_view * vec3(1.0, -1.0, 1.0);
    float len_sq = dot(high_view, high_view);
    float fov = abs(acos(dot(high_view, low_view)/len_sq));
    float eye_z_spherical = rp_geom_radius.x/sin(fov*0.5);
    vec3 eye_pos = geom_mode < 2.5 ?
        vec3(0.0, 0.0, eye_z_spherical) :
        vec3(0.0, 0.0, max(rp_geom_view_dist.x, eye_z_spherical));
    int num_points = 9;
    vec3 global_coords[9];
    global_coords[0] = v3m3(uv_to_xyz(vec2(0.0, 0.0), geom_aspect, geom_mode), local_to_global);
    global_coords[1] = v3m3(uv_to_xyz(vec2(0.0, -0.5), geom_aspect, geom_mode), local_to_global);
    global_coords[2] = v3m3(uv_to_xyz(vec2(0.0, 0.5), geom_aspect, geom_mode), local_to_global);
    global_coords[3] = v3m3(uv_to_xyz(vec2(-0.5, 0.0), geom_aspect, geom_mode), local_to_global);
    global_coords[4] = v3m3(uv_to_xyz(vec2(0.5, 0.0), geom_aspect, geom_mode), local_to_global);
    global_coords[5] = v3m3(uv_to_xyz(vec2(-0.5, -0.5), geom_aspect, geom_mode), local_to_global);
    global_coords[6] = v3m3(uv_to_xyz(vec2(0.5, -0.5), geom_aspect, geom_mode), local_to_global);
    global_coords[7] = v3m3(uv_to_xyz(vec2(-0.5, 0.5), geom_aspect, geom_mode), local_to_global);
    global_coords[8] = v3m3(uv_to_xyz(vec2(0.5, 0.5), geom_aspect, geom_mode), local_to_global);
    float num_negative_z_coords = 0.0;
    for(int i = 0; i < num_points; i++)
    {
        num_negative_z_coords += float(global_coords[0].z < 0.0);
    }
    return num_negative_z_coords > 0.5 ? eye_pos :
        get_ideal_global_eye_pos_for_points(eye_pos, geom_aspect,
            global_coords, num_points);
}

void main()
{    vec2 tex_uv;
    vec4 video_and_texture_size_inv;
    vec2 output_size_inv;
    vec3 eye_pos_local;
    vec4 geom_aspect_and_overscan;
    vec3 global_to_local_row0;
    vec3 global_to_local_row1;
    vec3 global_to_local_row2;

   gl_Position = mul(u_modelViewProj, vec4(a_position.xyz, 1.0));
   tex_uv = TexCoord;
    video_and_texture_size_inv =
        vec4(1.0, 1.0, 1.0, 1.0) / vec4(RP_SourceSize.xy, RP_SourceSize.xy);
    output_size_inv = vec2(1.0, 1.0)/RP_OutputSize.xy;
    float viewport_aspect_ratio = RP_OutputSize.xy.x/RP_OutputSize.xy.y;
    vec2 geom_aspect = get_aspect_vector(viewport_aspect_ratio);
    vec2 geom_overscan = get_geom_overscan_vector();
    geom_aspect_and_overscan = vec4(geom_aspect, geom_overscan);
        vec2 geom_tilt_angle = get_geom_tilt_angle_vector();
        vec2 sin_tilt = sin(geom_tilt_angle);
        vec2 cos_tilt = cos(geom_tilt_angle);
              M3 rot_x_matrix = m3(
                  1.0, 0.0, 0.0,
                  0.0, cos_tilt.y, -sin_tilt.y,
                  0.0, sin_tilt.y, cos_tilt.y);
              M3 rot_y_matrix = m3(
                  cos_tilt.x, 0.0, sin_tilt.x,
                  0.0, 1.0, 0.0,
                  -sin_tilt.x, 0.0, cos_tilt.x);
              M3 local_to_global =
                  m3m3(rot_x_matrix, rot_y_matrix);
        M3 global_to_local = m3t(local_to_global);
        global_to_local_row0 = vec3(global_to_local.c0.x, global_to_local.c0.y, global_to_local.c0.z);
        global_to_local_row1 = vec3(global_to_local.c1.x, global_to_local.c1.y, global_to_local.c1.z);
        global_to_local_row2 = vec3(global_to_local.c2.x, global_to_local.c2.y, global_to_local.c2.z);
        float geom_mode = rp_geom_mode_runtime.x;
    vec3 eye_pos_global =
        get_ideal_global_eye_pos(local_to_global, geom_aspect, geom_mode);
    eye_pos_local = v3m3(eye_pos_global, global_to_local);
    v_p11_tex_uv = tex_uv;
    v_p11_video_and_texture_size_inv = video_and_texture_size_inv;
    v_p11_output_size_inv = output_size_inv;
    v_p11_eye_pos_local = eye_pos_local;
    v_p11_geom_aspect_and_overscan = geom_aspect_and_overscan;
    v_p11_global_to_local_row0 = global_to_local_row0;
    v_p11_global_to_local_row1 = global_to_local_row1;
    v_p11_global_to_local_row2 = global_to_local_row2;
}

