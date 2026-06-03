package ru.proga.gui.view;

import ru.proga.gui.localization.Localization;
import ru.proga.utility.Address;
import ru.proga.utility.Coordinates;
import ru.proga.utility.Location;
import ru.proga.utility.Route;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Визуализация маршрутов: рисование через {@link Graphics2D}, цвет по {@code ownerId},
 * клик — информация о маршруте, простая анимация появления.
 */
public class RouteCanvasPanel extends JPanel {
    private static final int ANIMATION_MS = 450;
    private static final int ANIMATION_TICK_MS = 30;
    private static final int PADDING = 28;
    private static final double MIN_RADIUS = 6;
    private static final double MAX_RADIUS = 22;

    private final List<Route> routes = new ArrayList<>();
    private final Map<Long, DrawnRoute> drawnRoutes = new HashMap<>();
    private final Map<Long, Float> appearProgress = new HashMap<>();

    private Long selectedRouteId;
    private Consumer<Route> routeClickListener;
    private Consumer<Route> routeEditListener;
    private Timer animationTimer;

    private double worldMinX;
    private double worldMaxX;
    private double worldMinY;
    private double worldMaxY;

    public RouteCanvasPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(400, 400));
        setMinimumSize(new Dimension(200, 200));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                onMouseClick(e);
            }
        });
    }

    public void setRouteClickListener(Consumer<Route> listener) {
        this.routeClickListener = listener;
    }

    public void setRouteEditListener(Consumer<Route> listener) {
        this.routeEditListener = listener;
    }

    public void setSelectedRouteId(Long routeId) {
        this.selectedRouteId = routeId;
        repaint();
    }

    /**
     * Обновить список маршрутов (после show или Streams-фильтра).
     */
    public void setRoutes(List<Route> newRoutes) {
        java.util.Set<Long> previousIds = new java.util.HashSet<>(appearProgress.keySet());
        routes.clear();
        if (newRoutes != null) {
            routes.addAll(newRoutes);
        }

        java.util.Set<Long> currentIds = new java.util.HashSet<>();
        for (Route route : routes) {
            currentIds.add(route.getId());
            if (!previousIds.contains(route.getId())) {
                appearProgress.put(route.getId(), 0f);
            }
        }
        appearProgress.keySet().retainAll(currentIds);

        recomputeWorldBounds();
        startAppearAnimationIfNeeded();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawnRoutes.clear();

        if (routes.isEmpty()) {
            drawEmptyMessage(g2);
            g2.dispose();
            return;
        }

        for (Route route : routes) {
            float progress = appearProgress.getOrDefault(route.getId(), 1f);
            drawRoute(g2, route, progress);
        }

        g2.dispose();
    }

    private void drawEmptyMessage(Graphics2D g2) {
        String text = Localization.get("canvas.empty");
        g2.setColor(Color.GRAY);
        g2.setFont(g2.getFont().deriveFont(Font.ITALIC, 14f));
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(text)) / 2;
        int y = getHeight() / 2;
        g2.drawString(text, x, y);
    }

    private void drawRoute(Graphics2D g2, Route route, float appearProgress) {
        Coordinates coords = route.getCoordinates();
        if (coords == null) {
            return;
        }

        double cx = toScreenX(coords.getX());
        double cy = toScreenY(coords.getY());
        double radius = radiusForDistance(route.getDistance()) * ease(appearProgress);

        Color base = colorForOwner(route.getOwnerId());
        Color fill = blend(base, appearProgress);
        boolean selected = selectedRouteId != null && selectedRouteId == route.getId();

        Location from = route.getFrom();
        Address to = route.getTo();
        if (from != null && from.getX() != null && from.getY() != null) {
            double fx = toScreenX(from.getX());
            double fy = toScreenY(from.getY());
            g2.setStroke(new BasicStroke(selected ? 3f : 2f));
            g2.setColor(withAlpha(base, (int) (180 * appearProgress)));
            g2.draw(new Line2D.Double(fx, fy, cx, cy));
        }
        if (to != null) {
            double tx = toScreenX(to.getX());
            double ty = toScreenY(to.getY());
            g2.setStroke(new BasicStroke(selected ? 3f : 2f));
            g2.setColor(withAlpha(base.darker(), (int) (200 * appearProgress)));
            g2.draw(new Line2D.Double(cx, cy, tx, ty));
        }

        Ellipse2D.Double circle = new Ellipse2D.Double(cx - radius, cy - radius, radius * 2, radius * 2);
        g2.setColor(fill);
        g2.fill(circle);
        g2.setColor(selected ? Color.BLACK : base.darker());
        g2.setStroke(new BasicStroke(selected ? 2.5f : 1.5f));
        g2.draw(circle);

        if (appearProgress > 0.5f && route.getName() != null) {
            g2.setColor(Color.DARK_GRAY);
            g2.setFont(g2.getFont().deriveFont(11f));
            g2.drawString(route.getName(), (float) (cx + radius + 4), (float) (cy + 4));
        }

        Rectangle2D bounds = circle.getBounds2D();
        drawnRoutes.put(route.getId(), new DrawnRoute(route, bounds));
    }

    private void onMouseClick(MouseEvent e) {
        for (DrawnRoute drawn : drawnRoutes.values()) {
            if (drawn.bounds().contains(e.getX(), e.getY())) {
                selectedRouteId = drawn.route().getId();
                repaint();
                if (e.getClickCount() >= 2) {
                    if (routeEditListener != null) {
                        routeEditListener.accept(drawn.route());
                    }
                } else {
                    showRouteDetails(drawn.route());
                }
                if (routeClickListener != null) {
                    routeClickListener.accept(drawn.route());
                }
                return;
            }
        }
    }

    private void showRouteDetails(Route route) {
        String message = Localization.format(
                "canvas.details",
                route.getId(),
                route.getName(),
                route.getCoordinates() != null ? route.getCoordinates().getX() : "",
                route.getCoordinates() != null ? route.getCoordinates().getY() : "",
                route.getDistance(),
                route.getOwnerId()
        );
        javax.swing.JOptionPane.showMessageDialog(
                this,
                message,
                Localization.get("canvas.details.title"),
                javax.swing.JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void recomputeWorldBounds() {
        worldMinX = Double.POSITIVE_INFINITY;
        worldMaxX = Double.NEGATIVE_INFINITY;
        worldMinY = Double.POSITIVE_INFINITY;
        worldMaxY = Double.NEGATIVE_INFINITY;

        for (Route route : routes) {
            includePoint(route.getCoordinates());
            Location from = route.getFrom();
            if (from != null && from.getX() != null && from.getY() != null) {
                include(from.getX(), from.getY());
            }
            Address to = route.getTo();
            if (to != null) {
                include(to.getX(), to.getY());
            }
        }

        if (worldMinX == Double.POSITIVE_INFINITY) {
            worldMinX = -100;
            worldMaxX = 100;
            worldMinY = -100;
            worldMaxY = 100;
        }
        if (Math.abs(worldMaxX - worldMinX) < 1) {
            worldMaxX += 50;
            worldMinX -= 50;
        }
        if (Math.abs(worldMaxY - worldMinY) < 1) {
            worldMaxY += 50;
            worldMinY -= 50;
        }
    }

    private void includePoint(Coordinates coordinates) {
        if (coordinates != null) {
            include(coordinates.getX(), coordinates.getY());
        }
    }

    private void include(double x, double y) {
        worldMinX = Math.min(worldMinX, x);
        worldMaxX = Math.max(worldMaxX, x);
        worldMinY = Math.min(worldMinY, y);
        worldMaxY = Math.max(worldMaxY, y);
    }

    private double toScreenX(double worldX) {
        int w = Math.max(1, getWidth() - 2 * PADDING);
        return PADDING + (worldX - worldMinX) / (worldMaxX - worldMinX) * w;
    }

    private double toScreenY(double worldY) {
        int h = Math.max(1, getHeight() - 2 * PADDING);
        // ось Y экрана направлена вниз — инвертируем
        return PADDING + (worldMaxY - worldY) / (worldMaxY - worldMinY) * h;
    }

    private static double radiusForDistance(long distance) {
        double scaled = MIN_RADIUS + Math.log10(Math.max(2, distance)) * 4;
        return Math.min(MAX_RADIUS, scaled);
    }

    private static Color colorForOwner(int ownerId) {
        float hue = (ownerId * 47) % 360 / 360f;
        return Color.getHSBColor(hue, 0.65f, 0.85f);
    }

    private static Color blend(Color color, float progress) {
        int alpha = (int) (255 * progress);
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.min(255, alpha));
    }

    private static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.min(255, alpha));
    }

    private static float ease(float t) {
        return t * t * (3f - 2f * t);
    }

    private void startAppearAnimationIfNeeded() {
        boolean needsAnimation = appearProgress.values().stream().anyMatch(p -> p < 1f);
        if (!needsAnimation) {
            return;
        }
        if (animationTimer != null && animationTimer.isRunning()) {
            return;
        }
        animationTimer = new Timer(ANIMATION_TICK_MS, e -> {
            boolean running = false;
            for (Map.Entry<Long, Float> entry : appearProgress.entrySet()) {
                float next = entry.getValue() + (float) ANIMATION_TICK_MS / ANIMATION_MS;
                if (next >= 1f) {
                    entry.setValue(1f);
                } else {
                    entry.setValue(next);
                    running = true;
                }
            }
            repaint();
            if (!running) {
                ((Timer) e.getSource()).stop();
            }
        });
        animationTimer.start();
    }

    private record DrawnRoute(Route route, Rectangle2D bounds) {
    }
}
