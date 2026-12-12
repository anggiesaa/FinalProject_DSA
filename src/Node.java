/** Satu titik pada graph: pos damkar, kelurahan, atau simpang. */
public class Node {
    public final String id;
    public final String name;
    public final String type;

    public Node(String id, String name, String type) {
        this.id = id;
        this.name = name;
        this.type = type;
    }
}
