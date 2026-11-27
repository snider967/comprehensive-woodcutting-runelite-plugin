package com.comprehensivewoodcutting.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * Draws the 16x16 sidebar icon (a simple tree) in code, so there's no image file to ship.
 */
public final class PanelIcon
{
	private PanelIcon()
	{
	}

	public static BufferedImage create()
	{
		BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setColor(new Color(110, 72, 38));
		g.fillRect(7, 10, 3, 6);
		g.setColor(new Color(58, 140, 58));
		g.fillOval(2, 1, 12, 11);
		g.setColor(new Color(84, 170, 74));
		g.fillOval(4, 2, 6, 5);
		g.dispose();
		return image;
	}
}
