package bv_ws2526;


public class GeometricTransform {

	public enum InterpolationType {
		NEAREST("Nearest Neighbour"),
		BILINEAR("Bilinear");

		private final String name;
	    private InterpolationType(String s) { name = s; }
	    public String toString() { return this.name; }
	};

	public void perspective(RasterImage src, RasterImage dst, double angle, double perspectiveDistortion, InterpolationType interpolation) {
		switch(interpolation) {
		case NEAREST:
			perspectiveNearestNeighbour(src, dst, angle, perspectiveDistortion);
			break;
		case BILINEAR:
			perspectiveBilinear(src, dst, angle, perspectiveDistortion);
			break;
		default:
			break;
		}

	}

	/**
	 * @param src source image
	 * @param dst destination Image
	 * @param angle rotation angle in degrees
	 * @param perspectiveDistortion amount of the perspective distortion
	 */
	public void perspectiveNearestNeighbour(RasterImage src, RasterImage dst, double angle, double s) {
	    int widthSrc = src.width;
	    int heightSrc = src.height;
	    int widthDst = dst.width;
	    int heightDst = dst.height;

	    int[] srcData = src.argb;
	    int[] dstData = dst.argb;

	    double angleRad = Math.toRadians(angle);
	    double sinA = Math.sin(angleRad);
	    double cosA = Math.cos(angleRad);

	    double halfSrcW = widthSrc / 2.0;
	    double halfSrcH = heightSrc / 2.0;
	    double halfDstW = widthDst / 2.0;
	    double halfDstH = heightDst / 2.0;

	    for (int yd = 0; yd < heightDst; yd++) {
	        for (int xd = 0; xd < widthDst; xd++) {
	            // Zielkoordinaten relativ zum Bildmittelpunkt
	            double xdStrich = xd - halfDstW;
	            double ydStrich = yd - halfDstH;

	            // Inverse perspektivische Projektion
	            double ysStrich = ydStrich / (cosA - s * sinA * ydStrich);
	            double xsStrich = xdStrich * (1 + s * sinA * ysStrich);

	            // Zurück in Quellbild-Koordinaten
	            double xs = xsStrich + halfSrcW;
	            double ys = ysStrich + halfSrcH;

	            int xNearest = (int)Math.round(xs);
	            int yNearest = (int)Math.round(ys);

	            // Hintergrund weiß, falls außerhalb
	            if (xNearest < 0 || yNearest < 0 || xNearest >= widthSrc || yNearest >= heightSrc) {
	                dstData[yd * widthDst + xd] = 0xFFFFFFFF;
	            } else {
	                dstData[yd * widthDst + xd] = srcData[yNearest * widthSrc + xNearest];
	            }
	        }
	    }
	}


	/**
	 * @param src source image
	 * @param dst destination Image
	 * @param angle rotation angle in degrees
	 * @param perspectiveDistortion amount of the perspective distortion
	 */
	public void perspectiveBilinear(RasterImage src, RasterImage dst, double angle, double s) {
	    int widthDst = dst.width;
	    int heightDst = dst.height;
	    int widthSrc = src.width;
	    int heightSrc = src.height;

	    double angleRad = Math.toRadians(angle);
	    double sinA = Math.sin(angleRad);
	    double cosA = Math.cos(angleRad);

	    double halfSrcW = widthSrc / 2.0;
	    double halfSrcH = heightSrc / 2.0;
	    double halfDstW = widthDst / 2.0;
	    double halfDstH = heightDst / 2.0;

	    int[] srcData = src.argb;
	    int[] dstData = dst.argb;



	    for (int yd = 0; yd < heightDst; yd++) {
	        for (int xd = 0; xd < widthDst; xd++) {
	            double xdStrich = xd - halfDstW;
	            double ydStrich = yd - halfDstH;


	            double ysStrich = ydStrich / (cosA - s * sinA * ydStrich);
	            double xsStrich = xdStrich * (1 + s * sinA * ysStrich);

	            double xs = xsStrich + halfSrcW;
	            double ys = ysStrich + halfSrcH;

	            // Bilinear interpolation
	            int x0 = (int)Math.floor(xs);
	            int y0 = (int)Math.floor(ys);
	            int x1 = x0 + 1;
	            int y1 = y0 + 1;
	            double dx = xs - x0;
	            double dy = ys - y0;

	            int c00 = getPixel(srcData, widthSrc, heightSrc, x0, y0);
	            int c10 = getPixel(srcData, widthSrc, heightSrc, x1, y0);
	            int c01 = getPixel(srcData, widthSrc, heightSrc, x0, y1);
	            int c11 = getPixel(srcData, widthSrc, heightSrc, x1, y1);

	            int a00 = (c00 >> 24) & 0xFF;
	            int r00 = (c00 >> 16) & 0xFF;
	            int g00 = (c00 >> 8) & 0xFF;
	            int b00 = c00 & 0xFF;

	            int a10 = (c10 >> 24) & 0xFF;
	            int r10 = (c10 >> 16) & 0xFF;
	            int g10 = (c10 >> 8) & 0xFF;
	            int b10 = c10 & 0xFF;

	            int a01 = (c01 >> 24) & 0xFF;
	            int r01 = (c01 >> 16) & 0xFF;
	            int g01 = (c01 >> 8) & 0xFF;
	            int b01 = c01 & 0xFF;

	            int a11 = (c11 >> 24) & 0xFF;
	            int r11 = (c11 >> 16) & 0xFF;
	            int g11 = (c11 >> 8) & 0xFF;
	            int b11 = c11 & 0xFF;

				double a_interp = a00 * (1 - dx) * (1 - dy)
						+ a10 * dx * (1 - dy)
						+ a01 * (1 - dx) * dy
						+ a11 * dx * dy;

				double r_interp = r00 * (1 - dx) * (1 - dy)
						+ r10 * dx * (1 - dy)
						+ r01 * (1 - dx) * dy
						+ r11 * dx * dy;

				double g_interp = g00 * (1 - dx) * (1 - dy)
						+ g10 * dx * (1 - dy)
						+ g01 * (1 - dx) * dy
						+ g11 * dx * dy;

				double b_interp = b00 * (1 - dx) * (1 - dy)
						+ b10 * dx * (1 - dy)
						+ b01 * (1 - dx) * dy
						+ b11 * dx * dy;


				int a = (int)Math.round(a_interp);
				int r = (int)Math.round(r_interp);
				int g = (int)Math.round(g_interp);
				int b = (int)Math.round(b_interp);

				a = Math.max(0, Math.min(255, a));
				r = Math.max(0, Math.min(255, r));
				g = Math.max(0, Math.min(255, g));
				b = Math.max(0, Math.min(255, b));


				dstData[yd * widthDst + xd] = (a << 24) | (r << 16) | (g << 8) | b;


	        }
	    }
	}



    private int getPixel(int[] srcData, int widthSrc, int heightSrc, int x, int y) {
        if (x < 0 || y < 0 || x >= widthSrc || y >= heightSrc) {
            return 0xFFFFFFFF;
        }
        return srcData[y * widthSrc + x];
    }


}
 		   		   	 	



