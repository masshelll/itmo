package ru.proga.gui.view;

import ru.proga.gui.localization.Localization;
import ru.proga.gui.model.RouteTableModel;
import ru.proga.utility.Address;
import ru.proga.utility.Coordinates;
import ru.proga.utility.Location;
import ru.proga.utility.Route;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Визуализация маршрутов с масштабом.
 */
public class RouteCanvasPanel extends JPanel {
    private final RouteMapView mapView;
    private final JButton fitButton;
    private final JLabel hintLabel;

    public RouteCanvasPanel() {
        super(new BorderLayout(0, 4));
        setBackground(Color.WHITE);

        fitButton = new JButton();
        hintLabel = new JLabel();
        fitButton.setFocusable(false);

        mapView = new RouteMapView();
        fitButton.addActionListener(e -> mapView.fitToRoutes());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        toolbar.add(fitButton);
        toolbar.add(hintLabel);

        add(toolbar, BorderLayout.NORTH);
        add(mapView, BorderLayout.CENTER);

        refreshLocale();
    }

    public void refreshLocale() {
        fitButton.setText(Localization.get("canvas.fit"));
        mapView.repaint();
    }

    public void setRouteClickListener(Consumer<Route> listener) {
        mapView.setRouteClickListener(listener);
    }

    public void setRouteEditListener(Consumer<Route> listener) {
        mapView.setRouteEditListener(listener);
    }

    public void setSelectedRouteId(Long routeId) {
        mapView.setSelectedRouteId(routeId);
    }

    public void setRoutes(List<Route> newRoutes) {
        mapView.setRoutes(newRoutes);
    }

    /**
     * Холст
     */
    private static final class RouteMapView extends JPanel {
        private static final int ANIMATION_MS = 450;
        private static final int ANIMATION_TICK_MS = 30;
        private static final int PADDING = 28;
        private static final double MIN_RADIUS = 6;
        private static final double MAX_RADIUS = 22;
        private static final double MIN_SCALE = 0.02;
        private static final double MAX_SCALE = 500;
        private static final int PAN_CLICK_THRESHOLD_PX = 5;

        private final List<Route> routes = new ArrayList<>();
        private final Map<Long, DrawnRoute> drawnRoutes = new HashMap<>();
        private final Map<Long, Float> appearProgress = new HashMap<>();

        private Long selectedRouteId;
        private Consumer<Route> routeClickListener;
        private Consumer<Route> routeEditListener;
        private Timer animationTimer;
        private Timer singleClickTimer;
        private static final int SINGLE_CLICK_DELAY_MS = 280;

        private double worldMinX;
        private double worldMaxX;
        private double worldMinY;
        private double worldMaxY;

        private double viewCenterX;
        private double viewCenterY;
        private double scale = 1;
        private boolean userAdjustedView;

        private int panStartX;
        private int panStartY;
        private int panLastX;
        private int panLastY;
        private boolean panning;
        private boolean suppressClick;

        RouteMapView() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(400, 400));
            setMinimumSize(new Dimension(200, 200));

            MouseAdapter navigation = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (SwingUtilities.isLeftMouseButton(e) || SwingUtilities.isMiddleMouseButton(e)) {
                        panning = true;
                        suppressClick = false;
                        panStartX = panLastX = e.getX();
                        panStartY = panLastY = e.getY();
                        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    }
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    if (!panning) {
                        return;
                    }
                    int dx = e.getX() - panLastX;
                    int dy = e.getY() - panLastY;
                    panLastX = e.getX();
                    panLastY = e.getY();
                    if (Math.hypot(e.getX() - panStartX, e.getY() - panStartY) > PAN_CLICK_THRESHOLD_PX) {
                        suppressClick = true;
                    }
                    panByPixels(dx, dy);
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    panning = false;
                    setCursor(Cursor.getDefaultCursor());
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    if (SwingUtilities.isRightMouseButton(e)) {
                        return;
                    }
                    if (e.getClickCount() >= 2) {
                        if (singleClickTimer != null && singleClickTimer.isRunning()) {
                            singleClickTimer.stop();
                        }
                        if (!suppressClick) {
                            onMouseDoubleClick(e);
                        }
                        return;
                    }
                    if (suppressClick || e.getClickCount() != 1) {
                        return;
                    }
                    scheduleSingleClick(e);
                }

                @Override
                public void mouseWheelMoved(MouseWheelEvent e) {
                    double factor = e.getWheelRotation() < 0 ? 1.15 : 1 / 1.15;
                    zoomAtScreen(e.getX(), e.getY(), factor);
                }
            };
            addMouseListener(navigation);
            addMouseMotionListener(navigation);
            addMouseWheelListener(navigation);
        }

        void setRouteClickListener(Consumer<Route> listener) {
            this.routeClickListener = listener;
        }

        void setRouteEditListener(Consumer<Route> listener) {
            this.routeEditListener = listener;
        }

        void setSelectedRouteId(Long routeId) {
            this.selectedRouteId = routeId;
            repaint();
        }

        void setRoutes(List<Route> newRoutes) {
            List<Route> incoming = newRoutes != null ? newRoutes : List.of();
            if (RouteTableModel.routesSnapshotEqual(routes, incoming)) {
                return;
            }

            java.util.Set<Long> previousIds = new java.util.HashSet<>(appearProgress.keySet());
            routes.clear();
            routes.addAll(incoming);

            java.util.Set<Long> currentIds = new java.util.HashSet<>();
            for (Route route : routes) {
                currentIds.add(route.getId());
                if (!previousIds.contains(route.getId())) {
                    appearProgress.put(route.getId(), 0f);
                }
            }
            appearProgress.keySet().retainAll(currentIds);

            recomputeWorldBounds();
            if (!userAdjustedView) {
                fitToRoutes();
            }
            startAppearAnimationIfNeeded();
            repaint();
        }

        void fitToRoutes() {
            recomputeWorldBounds();
            viewCenterX = (worldMinX + worldMaxX) / 2;
            viewCenterY = (worldMinY + worldMaxY) / 2;
            double rangeX = Math.max(worldMaxX - worldMinX, 1);
            double rangeY = Math.max(worldMaxY - worldMinY, 1);
            int w = Math.max(1, getWidth() - 2 * PADDING);
            int h = Math.max(1, getHeight() - 2 * PADDING);
            scale = clampScale(Math.min(w / rangeX, h / rangeY) * 0.88);
            userAdjustedView = false;
            repaint();
        }

        void zoomByFactor(double factor) {
            zoomAtScreen(getWidth() / 2.0, getHeight() / 2.0, factor);
        }

        private void panByPixels(int dx, int dy) {
            viewCenterX -= dx / scale;
            viewCenterY += dy / scale;
            userAdjustedView = true;
            repaint();
        }

        private void zoomAtScreen(double screenX, double screenY, double factor) {
            double worldX = screenToWorldX(screenX);
            double worldY = screenToWorldY(screenY);
            scale = clampScale(scale * factor);
            viewCenterX = worldX - (screenX - getWidth() / 2.0) / scale;
            viewCenterY = worldY + (screenY - getHeight() / 2.0) / scale;
            userAdjustedView = true;
            repaint();
        }

        private double clampScale(double value) {
            return Math.max(MIN_SCALE, Math.min(MAX_SCALE, value));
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

            drawGrid(g2);

            for (Route route : routes) {
                float progress = appearProgress.getOrDefault(route.getId(), 1f);
                drawRoute(g2, route, progress);
            }

            g2.dispose();
        }

        private void drawGrid(Graphics2D g2) {
            double spanX = (getWidth() - 2.0 * PADDING) / scale;
            double spanY = (getHeight() - 2.0 * PADDING) / scale;
            if (spanX <= 0 || spanY <= 0) {
                return;
            }
            double step = niceGridStep(Math.min(spanX, spanY) / 8);
            double startX = Math.floor((viewCenterX - spanX / 2) / step) * step;
            double endX = viewCenterX + spanX / 2;
            double startY = Math.floor((viewCenterY - spanY / 2) / step) * step;
            double endY = viewCenterY + spanY / 2;

            g2.setColor(new Color(235, 235, 235));
            g2.setStroke(new BasicStroke(1f));
            for (double wx = startX; wx <= endX; wx += step) {
                double sx = toScreenX(wx);
                g2.draw(new Line2D.Double(sx, PADDING, sx, getHeight() - PADDING));
            }
            for (double wy = startY; wy <= endY; wy += step) {
                double sy = toScreenY(wy);
                g2.draw(new Line2D.Double(PADDING, sy, getWidth() - PADDING, sy));
            }
        }

        private static double niceGridStep(double raw) {
            if (raw <= 0) {
                return 1;
            }
            double magnitude = Math.pow(10, Math.floor(Math.log10(raw)));
            double normalized = raw / magnitude;
            if (normalized < 1.5) {
                return magnitude;
            }
            if (normalized < 3.5) {
                return 2 * magnitude;
            }
            if (normalized < 7.5) {
                return 5 * magnitude;
            }
            return 10 * magnitude;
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
                g2.setStroke(new BasicStroke((float) Math.max(1, (selected ? 3 : 2) / Math.sqrt(scale))));
                g2.setColor(withAlpha(base, (int) (180 * appearProgress)));
                g2.draw(new Line2D.Double(fx, fy, cx, cy));
            }
            if (to != null) {
                double tx = toScreenX(to.getX());
                double ty = toScreenY(to.getY());
                g2.setStroke(new BasicStroke((float) Math.max(1, (selected ? 3 : 2) / Math.sqrt(scale))));
                g2.setColor(withAlpha(base.darker(), (int) (200 * appearProgress)));
                g2.draw(new Line2D.Double(cx, cy, tx, ty));
            }

            Ellipse2D.Double circle = new Ellipse2D.Double(cx - radius, cy - radius, radius * 2, radius * 2);
            g2.setColor(fill);
            g2.fill(circle);
            g2.setColor(selected ? Color.BLACK : base.darker());
            g2.setStroke(new BasicStroke(selected ? 2.5f : 1.5f));
            g2.draw(circle);

            if (appearProgress > 0.5f && route.getName() != null && scale > 0.15) {
                g2.setColor(Color.DARK_GRAY);
                g2.setFont(g2.getFont().deriveFont(11f));
                g2.drawString(route.getName(), (float) (cx + radius + 4), (float) (cy + 4));
            }

            drawnRoutes.put(route.getId(), new DrawnRoute(route, circle.getBounds2D()));
        }

        private void scheduleSingleClick(MouseEvent e) {
            if (singleClickTimer != null && singleClickTimer.isRunning()) {
                singleClickTimer.stop();
            }
            singleClickTimer = new Timer(SINGLE_CLICK_DELAY_MS, ev -> {
                ((Timer) ev.getSource()).stop();
                onMouseSingleClick(e);
            });
            singleClickTimer.setRepeats(false);
            singleClickTimer.start();
        }

        private void onMouseSingleClick(MouseEvent e) {
            DrawnRoute hit = findDrawnRouteAt(e.getX(), e.getY());
            if (hit == null) {
                return;
            }
            selectedRouteId = hit.route().getId();
            repaint();
            showRouteDetails(hit.route());
            if (routeClickListener != null) {
                routeClickListener.accept(hit.route());
            }
        }

        private void onMouseDoubleClick(MouseEvent e) {
            DrawnRoute hit = findDrawnRouteAt(e.getX(), e.getY());
            if (hit == null) {
                return;
            }
            selectedRouteId = hit.route().getId();
            repaint();
            if (routeClickListener != null) {
                routeClickListener.accept(hit.route());
            }
            if (routeEditListener != null) {
                routeEditListener.accept(hit.route());
            }
        }

        private DrawnRoute findDrawnRouteAt(int x, int y) {
            for (DrawnRoute drawn : drawnRoutes.values()) {
                if (drawn.bounds().contains(x, y)) {
                    return drawn;
                }
            }
            return null;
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
            return getWidth() / 2.0 + (worldX - viewCenterX) * scale;
        }

        private double toScreenY(double worldY) {
            return getHeight() / 2.0 - (worldY - viewCenterY) * scale;
        }

        private double screenToWorldX(double screenX) {
            return viewCenterX + (screenX - getWidth() / 2.0) / scale;
        }

        private double screenToWorldY(double screenY) {
            return viewCenterY - (screenY - getHeight() / 2.0) / scale;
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
}
