package mchorse.blockbuster.client.model;

public final class ModelBoxBaker
{
    private ModelBoxBaker()
    {
    }

    public static float[][] bake(int texU, int texV, float x, float y, float z, int dx, int dy, int dz, float delta, boolean mirror, float texW, float texH)
    {
        float f = x + dx;
        float f1 = y + dy;
        float f2 = z + dz;

        x = x - delta;
        y = y - delta;
        z = z - delta;
        f = f + delta;
        f1 = f1 + delta;
        f2 = f2 + delta;

        if (mirror)
        {
            float f3 = f;
            f = x;
            x = f3;
        }

        float[][] pos = {
            {x, y, z},   // 0 pt7
            {f, y, z},   // 1 pt
            {f, f1, z},  // 2 pt1
            {x, f1, z},  // 3 pt2
            {x, y, f2},  // 4 pt3
            {f, y, f2},  // 5 pt4
            {f, f1, f2}, // 6 pt5
            {x, f1, f2}, // 7 pt6
        };

        /* Per-quad: the four corner indices then u1,v1,u2,v2 (in texel units). */
        int[][] idx = {
            {5, 1, 2, 6},
            {0, 4, 7, 3},
            {5, 4, 0, 1},
            {2, 3, 7, 6},
            {1, 0, 3, 2},
            {4, 5, 6, 7},
        };

        float[][] uv = {
            {texU + dz + dx, texV + dz, texU + dz + dx + dz, texV + dz + dy},
            {texU, texV + dz, texU + dz, texV + dz + dy},
            {texU + dz, texV, texU + dz + dx, texV + dz},
            {texU + dz + dx, texV + dz, texU + dz + dx + dx, texV},
            {texU + dz, texV + dz, texU + dz + dx, texV + dz + dy},
            {texU + dz + dx + dz, texV + dz, texU + dz + dx + dz + dx, texV + dz + dy},
        };

        float[][] out = new float[24][];

        for (int q = 0; q < 6; q++)
        {
            int[] v = idx[q];
            float u1 = uv[q][0], v1 = uv[q][1], u2 = uv[q][2], v2 = uv[q][3];

            /* Vanilla TexturedQuad(...) per-vertex UV assignment (f=f1=0). */
            float[][] vu = {
                {u2 / texW, v1 / texH},
                {u1 / texW, v1 / texH},
                {u1 / texW, v2 / texH},
                {u2 / texW, v2 / texH},
            };

            /* Assemble the four vertices [x,y,z,u,v]. */
            float[][] verts = new float[4][];

            for (int i = 0; i < 4; i++)
            {
                float[] p = pos[v[i]];

                verts[i] = new float[] {p[0], p[1], p[2], vu[i][0], vu[i][1], 0, 0, 0};
            }

            /* Mirror reverses the vertex array (flipFace) before the normal is
             * derived from vertex order. */
            if (mirror)
            {
                float[][] flipped = new float[4][];

                for (int i = 0; i < 4; i++)
                {
                    flipped[i] = verts[3 - i];
                }

                verts = flipped;
            }

            double ax = verts[0][0] - verts[1][0];
            double ay = verts[0][1] - verts[1][1];
            double az = verts[0][2] - verts[1][2];
            double bx = verts[2][0] - verts[1][0];
            double by = verts[2][1] - verts[1][1];
            double bz = verts[2][2] - verts[1][2];

            double nx = by * az - bz * ay;
            double ny = bz * ax - bx * az;
            double nz = bx * ay - by * ax;
            double len = Math.sqrt(nx * nx + ny * ny + nz * nz);

            if (len != 0)
            {
                nx /= len;
                ny /= len;
                nz /= len;
            }

            for (int i = 0; i < 4; i++)
            {
                verts[i][5] = (float) nx;
                verts[i][6] = (float) ny;
                verts[i][7] = (float) nz;
                out[q * 4 + i] = verts[i];
            }
        }

        return out;
    }
}
