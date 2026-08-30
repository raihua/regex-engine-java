public class RegexEngine {
  public static void main(String[] args) {
    
  }
}

class Node {
  Node left;
  Node right;
  Node child;
  String type;
  String value;

  public Node(type, value, left, right, child) {
    this.type = type;
    this.value = value;
    this.left = left;
    this.right = right;
    this.child = child;
  }
}
