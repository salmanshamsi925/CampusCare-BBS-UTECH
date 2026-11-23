package com.campuscare.service;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/**
 * Service managing photo uploads, local disk storage, and thumbnail generation for complaints.
 */
public class ImageService {
    private static final String UPLOADS_DIR = "uploads";

    static {
        File dir = new File(UPLOADS_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    /**
     * Copies a user-selected image to the local uploads directory.
     * @param sourceFile The file chosen via JFileChooser
     * @param complaintId The complaint ID prefix
     * @return The saved relative path, or null if failed
     */
    public static String saveUploadedImage(File sourceFile, String complaintId) {
        if (sourceFile == null || !sourceFile.exists()) {
            return null;
        }

        try {
            String originalName = sourceFile.getName();
            String ext = "";
            int dotIndex = originalName.lastIndexOf('.');
            if (dotIndex > 0) {
                ext = originalName.substring(dotIndex);
            } else {
                ext = ".jpg";
            }

            String targetFileName = "proof_" + complaintId + "_" + System.currentTimeMillis() + ext;
            File targetFile = new File(UPLOADS_DIR, targetFileName);

            Files.copy(sourceFile.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return targetFile.getPath();
        } catch (IOException e) {
            System.err.println("Error saving image: " + e.getMessage());
            return null;
        }
    }

    /**
     * Scales an image smoothly preserving aspect ratio to fit inside target dimensions.
     */
    public static ImageIcon createThumbnail(String imagePath, int maxWidth, int maxHeight) {
        if (imagePath == null || imagePath.trim().isEmpty()) {
            return null;
        }

        File file = new File(imagePath);
        if (!file.exists()) {
            return null;
        }

        try {
            BufferedImage original = ImageIO.read(file);
            if (original == null) return null;

            int origW = original.getWidth();
            int origH = original.getHeight();

            double ratio = Math.min((double) maxWidth / origW, (double) maxHeight / origH);
            int newW = Math.max(1, (int) (origW * ratio));
            int newH = Math.max(1, (int) (origH * ratio));

            BufferedImage scaled = new BufferedImage(newW, newH, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = scaled.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.drawImage(original, 0, 0, newW, newH, null);
            g2.dispose();

            return new ImageIcon(scaled);
        } catch (Exception e) {
            System.err.println("Error creating thumbnail: " + e.getMessage());
            return null;
        }
    }

    /**
     * Creates a dummy sample illustration photo on disk if none exists,
     * so that demo complaints can immediately display nice visual proof.
     */
    public static String createSamplePhotoIfNotExists(String filename, String titleText, Color bgColor) {
        File target = new File(UPLOADS_DIR, filename);
        if (target.exists()) {
            return target.getPath();
        }

        try {
            int w = 600;
            int h = 400;
            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = img.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // Background
            g2.setColor(bgColor != null ? bgColor : new Color(0xEE, 0xF2, 0xF6));
            g2.fillRect(0, 0, w, h);

            // Watermark grid pattern
            g2.setColor(new Color(0xDD, 0xE2, 0xEA));
            for (int i = 0; i < w; i += 40) {
                g2.drawLine(i, 0, i, h);
            }
            for (int j = 0; j < h; j += 40) {
                g2.drawLine(0, j, w, j);
            }

            // Accent card inside
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(50, 50, w - 100, h - 100, 24, 24);
            g2.setColor(new Color(0xCC, 0xD4, 0xE0));
            g2.drawRoundRect(50, 50, w - 100, h - 100, 24, 24);

            // Icon / Tag
            g2.setColor(new Color(0x0D, 0x94, 0x88));
            g2.fillRoundRect(80, 80, 120, 36, 12, 12);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.drawString("PHOTO PROOF", 92, 103);

            // Title
            g2.setColor(new Color(0x0B, 0x12, 0x20));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
            g2.drawString(titleText, 80, 160);

            // Description note
            g2.setColor(new Color(0x64, 0x74, 0x8B));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            g2.drawString("Captured on-campus via BBS-UTECH CampusCare", 80, 200);
            g2.drawString("Status: Evidence verified by inspection team", 80, 226);

            g2.dispose();
            ImageIO.write(img, "png", target);
            return target.getPath();
        } catch (Exception e) {
            return null;
        }
    }
}
