package com.foodwise.view.components;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.Shape;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.transform.Scale;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Draws the Lucide icons in src/main/resources/icons as JavaFX shapes.
 * Each SVG is read once with the JDK's XML parser; its path/circle/line/polyline/rect
 * elements become {@link Shape}s stroked in the requested colour (Lucide icons are 24×24 outlines).
 */
public final class Icons {

    private static final double VIEWBOX = 24;
    private static final Map<String, Document> CACHE = new ConcurrentHashMap<>();

    private Icons() {
    }

    /** A {@code size}×{@code size} icon. Decorative: screen readers skip it (buttons carry their own label). */
    public static Node get(String name, double size, Color color) {
        Group shapes = new Group();
        for (Shape shape : shapes(load(name))) {
            shape.setFill(null);
            shape.setStroke(color);
            shape.setStrokeWidth(2);
            shape.setStrokeLineCap(StrokeLineCap.ROUND);
            shape.setStrokeLineJoin(StrokeLineJoin.ROUND);
            shapes.getChildren().add(shape);
        }
        shapes.getTransforms().add(new Scale(size / VIEWBOX, size / VIEWBOX, 0, 0));
        Pane box = new Pane(shapes);
        box.setMinSize(size, size);
        box.setPrefSize(size, size);
        box.setMaxSize(size, size);
        box.setMouseTransparent(true);
        box.setFocusTraversable(false);
        return box;
    }

    private static Document load(String name) {
        return CACHE.computeIfAbsent(name, n -> {
            try (InputStream in = Icons.class.getResourceAsStream("/icons/" + n + ".svg")) {
                if (in == null) {
                    throw new IllegalArgumentException("No icon named " + n + " in src/main/resources/icons");
                }
                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
                return factory.newDocumentBuilder().parse(in);
            } catch (IllegalArgumentException e) {
                throw e;
            } catch (Exception e) {
                throw new IllegalStateException("Could not read icon " + n, e);
            }
        });
    }

    private static List<Shape> shapes(Document svg) {
        List<Shape> shapes = new ArrayList<>();
        NodeList children = svg.getDocumentElement().getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            if (!(children.item(i) instanceof Element e)) {
                continue;
            }
            switch (e.getTagName()) {
                case "path" -> {
                    SVGPath path = new SVGPath();
                    path.setContent(e.getAttribute("d"));
                    shapes.add(path);
                }
                case "circle" -> shapes.add(new Circle(num(e, "cx"), num(e, "cy"), num(e, "r")));
                case "line" -> shapes.add(new Line(num(e, "x1"), num(e, "y1"), num(e, "x2"), num(e, "y2")));
                case "polyline" -> {
                    Polyline line = new Polyline();
                    for (String n : e.getAttribute("points").trim().split("[\\s,]+")) {
                        line.getPoints().add(Double.parseDouble(n));
                    }
                    shapes.add(line);
                }
                case "rect" -> {
                    Rectangle rect = new Rectangle(num(e, "x"), num(e, "y"), num(e, "width"), num(e, "height"));
                    rect.setArcWidth(2 * num(e, "rx"));
                    rect.setArcHeight(2 * (e.hasAttribute("ry") ? num(e, "ry") : num(e, "rx")));
                    shapes.add(rect);
                }
                default -> throw new IllegalStateException("Unsupported SVG element <" + e.getTagName() + ">");
            }
        }
        return shapes;
    }

    private static double num(Element e, String attribute) {
        String value = e.getAttribute(attribute);
        return value.isEmpty() ? 0 : Double.parseDouble(value);
    }
}
