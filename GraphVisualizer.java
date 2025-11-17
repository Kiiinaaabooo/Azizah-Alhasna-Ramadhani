import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.*;

// Main class to run the application
public class GraphVisualizer {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Example adjacency matrix (0 = no edge, 1 = edge)
            int[][] adjacencyMatrix = {
                {0, 1, 1, 0, 0},
                {1, 0, 1, 1, 0},
                {1, 1, 0, 1, 1},
                {0, 1, 1, 0, 1},
                {0, 0, 1, 1, 0}
            };
            
            Graph graph = new Graph(adjacencyMatrix);
            GraphVisualizerFrame frame = new GraphVisualizerFrame(graph);
            frame.setVisible(true);
        });
    }
}

// Graph class - represents the graph data structure
class Graph {
    private int[][] adjacencyMatrix;
    private int numVertices;
    private java.util.List<Vertex> vertices;
    private java.util.List<Edge> edges;
    
    public Graph(int[][] adjacencyMatrix) {
        this.adjacencyMatrix = adjacencyMatrix;
        this.numVertices = adjacencyMatrix.length;
        this.vertices = new ArrayList<>();
        this.edges = new ArrayList<>();
        initializeGraph();
    }
    
    private void initializeGraph() {
        // Create vertices
        for (int i = 0; i < numVertices; i++) {
            vertices.add(new Vertex(i));
        }
        
        // Create edges based on adjacency matrix
        for (int i = 0; i < numVertices; i++) {
            for (int j = i; j < numVertices; j++) {
                if (adjacencyMatrix[i][j] == 1) {
                    edges.add(new Edge(vertices.get(i), vertices.get(j)));
                }
            }
        }
    }
    
    public java.util.List<Vertex> getVertices() {
        return vertices;
    }
    
    public java.util.List<Edge> getEdges() {
        return edges;
    }
    
    public int getNumVertices() {
        return numVertices;
    }
}

// Vertex class - represents a node in the graph
class Vertex {
    private int id;
    private Point2D.Double position;
    private static final int RADIUS = 30;
    
    public Vertex(int id) {
        this.id = id;
        this.position = new Point2D.Double();
    }
    
    public int getId() {
        return id;
    }
    
    public Point2D.Double getPosition() {
        return position;
    }
    
    public void setPosition(double x, double y) {
        position.setLocation(x, y);
    }
    
    public int getRadius() {
        return RADIUS;
    }
    
    public void draw(Graphics2D g2d) {
        g2d.setColor(new Color(100, 149, 237));
        g2d.fillOval((int)(position.x - RADIUS), (int)(position.y - RADIUS), 
                     RADIUS * 2, RADIUS * 2);
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawOval((int)(position.x - RADIUS), (int)(position.y - RADIUS), 
                     RADIUS * 2, RADIUS * 2);
        
        // Draw vertex label
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        String label = String.valueOf(id);
        FontMetrics fm = g2d.getFontMetrics();
        int labelWidth = fm.stringWidth(label);
        int labelHeight = fm.getAscent();
        g2d.drawString(label, (int)(position.x - labelWidth/2), 
                      (int)(position.y + labelHeight/2 - 2));
    }
}

// Edge class - represents a connection between two vertices
class Edge {
    private Vertex start;
    private Vertex end;
    
    public Edge(Vertex start, Vertex end) {
        this.start = start;
        this.end = end;
    }
    
    public Vertex getStart() {
        return start;
    }
    
    public Vertex getEnd() {
        return end;
    }
    
    public void draw(Graphics2D g2d) {
        g2d.setColor(new Color(200, 200, 200));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine((int)start.getPosition().x, (int)start.getPosition().y,
                    (int)end.getPosition().x, (int)end.getPosition().y);
    }
}

// GraphLayout class - handles positioning of vertices
class GraphLayout {
    public static void circularLayout(Graph graph, int width, int height) {
        java.util.List<Vertex> vertices = graph.getVertices();
        int n = vertices.size();
        double centerX = width / 2.0;
        double centerY = height / 2.0;
        double radius = Math.min(width, height) * 0.35;
        
        for (int i = 0; i < n; i++) {
            double angle = 2 * Math.PI * i / n - Math.PI / 2;
            double x = centerX + radius * Math.cos(angle);
            double y = centerY + radius * Math.sin(angle);
            vertices.get(i).setPosition(x, y);
        }
    }
}

// GraphPanel class - handles rendering of the graph
class GraphPanel extends JPanel {
    private Graph graph;
    
    public GraphPanel(Graph graph) {
        this.graph = graph;
        setBackground(new Color(30, 30, 40));
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, 
                            RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Update layout
        GraphLayout.circularLayout(graph, getWidth(), getHeight());
        
        // Draw edges first (so they appear behind vertices)
        for (Edge edge : graph.getEdges()) {
            edge.draw(g2d);
        }
        
        // Draw vertices
        for (Vertex vertex : graph.getVertices()) {
            vertex.draw(g2d);
        }
    }
}

// Main frame class
class GraphVisualizerFrame extends JFrame {
    public GraphVisualizerFrame(Graph graph) {
        setTitle("Graph Visualizer - Adjacency Matrix");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        GraphPanel graphPanel = new GraphPanel(graph);
        add(graphPanel);
    }
}
