import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;


class Partition<E>{
/**
 * Implements Partition as a linked list
 */

   
    public Cluster<E> pheader;
    public Cluster<E> ptrailer;
    public int size=0;

    public Partition() {
        pheader=new Cluster<>(null, null);
        ptrailer=new Cluster<>(pheader, null);
        pheader.setNextCluster(ptrailer);

    }

    public Node<E> makeCluster(E x){
        Cluster<E> c=new Cluster<>(ptrailer.getPrevCluster(), ptrailer);
        Node<E> pos= c.addLast(x);
        this.addLast(c);
        return pos;

    }
    
    public Node<E> find(Node<E> n){
    
        return n.getCluster().first();

    }
     
    public void union(Node<E> p, Node<E> q){
       
        Cluster<E> a = find(p).getCluster();
        Cluster<E> b = find(q).getCluster();
        if (a==b){ return;}
        Cluster<E> c1 = min(a, b); //cluster to get merged
        Cluster<E> c2 = c1.equals(a)? b: a; //cluster to merge into
        
        c2.add(c1);

        Node<E> curr=c2.first();
        while(curr!=null) {          
            curr.setCluster(c2);
            curr=c2.after(curr);
        }
        
        remove(c1);

    }

    public E element(Node<E> n){
        return n.getElement();

    } 

    public int clusterSize(Node<E> n){
        Node<E> leader=find(n);
        return leader.getCluster().size();
        
    }

    public Node<E>[] clusterPositions(Node<E> p){
        Node<E> n= find(p);
        Cluster<E> c = n.getCluster();
        Node<E>[] positions=new Node[c.size()];
        Node<E> curr=c.first();
        for (int i=0; i<c.size(); i++){
            positions[i]=curr;
            curr=c.after(curr);

        }
        return positions;


    } 
    
    public Integer[] clusterSizes(){
        Cluster<E> curr=pheader.getNextCluster();
        Integer[] sizes=new Integer[size()];
        for (int i=0; i<size(); i++){
            sizes[i]=curr.size();
            curr=after(curr);

        }
        Arrays.sort(sizes, Collections.reverseOrder());

        return sizes;

    }

    public int numberOfClusters(){
        return size;
    }

    //Utility methods
    public int size(){
        return size;
    }

    public void addLast(Cluster<E> c){
        ptrailer.getPrevCluster().setNextCluster(c);
        ptrailer.setPrevCluster(c);
        size++;

    }

    public Cluster<E> after(Cluster<E> c){
        return c.getNextCluster();

    }

    public Cluster<E> before(Cluster<E> c){
        return c.getPrevCluster();

    }

    public Cluster<E> first() {
        return pheader.getNextCluster();
    }

    public void remove(Cluster<E> c){
        c.getPrevCluster().setNextCluster(c.getNextCluster());
        c.getNextCluster().setPrevCluster(c.getPrevCluster());
        size--;
    }

    //Helper methods
    public Cluster<E> min(Cluster<E> c1, Cluster<E> c2){
        return (c1.size()<=c2.size()? c1:c2);
    }

    public Node<E>[] getLeaders(){
        Node<E>[] leaders=new Node[size()];
        Cluster<E> curr = first();
        for (int i=0; i<size(); i++){
            leaders[i]=curr.first();
            curr=after(curr);
        }
        return leaders;
    }




    @Override
    public String toString(){
        StringBuilder sb = new StringBuilder("Partition\n|\n");
        Cluster<E> curr=this.first();
        while (curr !=ptrailer){
            sb.append(curr.toString());
            curr = this.after(curr);
        if (curr != ptrailer)
            sb.append("\n");
        }
        return sb.toString();
    }

}

class Cluster<E>{
    
    private Cluster<E> prevCluster; //pointer to previous cluster
    private Cluster<E> nextCluster; //pointer to the head of this cluster

    private Node<E> head;                      
    private Node<E> tail;                     
    /** Number of elements in the list */
    private int size = 0;    

    /** Constructs a new empty list. */
    public Cluster(Cluster<E> prevCluster, Cluster<E> nextCluster) {
        head = null;      // head
        tail = head;   // tail 
        this.prevCluster=prevCluster;
        this.nextCluster=nextCluster;
    }

    public void setNextCluster(Cluster<E> c){
        this.nextCluster=c;
    }

    public void setPrevCluster(Cluster<E> c){
        this.prevCluster= c;
    }

    public Cluster<E> getNextCluster(){
        return this.nextCluster;
    }

    public Cluster<E> getPrevCluster(){
        return this.prevCluster;
    }
        
        /**
     * Returns the number of elements in the list.
     * @return number of elements in the list
     */
    public int size(){
        return size;
    };

    /**
     * Tests whether the list is empty.
     * @return true if the list is empty, false otherwise
     */
    public boolean isEmpty(){
        return size==0;
    };

    /**
     * Returns the first Node in the list.
     *
     * @return the first Node in the list (or null, if empty)
     */
    public Node<E> first(){
        if (this.isEmpty()){
        return null;
        }
        return head;
    };

    /**
     * Returns the last Node in the list.
     *
     * @return the last Node in the list (or null, if empty)
     */
    public Node<E> last(){
        if (this.isEmpty()){
        return null;
        }
        return tail;
    }

    /**
     * Returns the Node immediately after Position p.
     * @param p   a Node of the list
     * @return the subsequent Node 
     */
  
    public Node<E> after(Node<E> p) {
        return p.getNext();
    }

    
    /**
     * Appends a cluster c to the end of this Cluster
     * @param c Cluster to be appended
     */
   public void add(Cluster<E> c){
        Node<E> n = c.first();
        n.setPrev(tail);
        tail.setNext(n);
        this.tail=c.tail;
        size=size+c.size;
        
   }

    /**
     * Inserts an element at the back of the list.
     *
     * @param e the new element
     * @return the Node representing the location of the new element
     */
 
    public Node<E> addLast(E e) {
        Node<E> n = new Node(null, e, null, this); //(prev, element, next, )
        if (this.isEmpty()) {
            head=n;
            tail=head;
            size++;
            return n;
        }
        
        n.setPrev(tail);
        tail.setNext(n);
        tail=n;
        size++;
        return n;    
    }

    // Debugging code
    /**
     * Produces a string representation of the contents of the list.
     * This exists for debugging purposes only.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("(");
        Node<E> walk = head;
        while (walk != null) {
            sb.append(walk.getElement());
            walk = walk.getNext();
            if (walk != null)
                sb.append(", ");
        }
        sb.append(")");
        return sb.toString();
    }       
        
}

class Node<E>{
            E element; //element
            Node<E> prev; //preceeding Node
            Node<E> next; //succeeding Node
            Cluster<E> cluster;


            Node(Node<E> prev, E element, Node<E> next, Cluster cluster){
                this.prev=prev;
                this.element=element;
                this.next=next;
                this.cluster=cluster;
            }

            //getters
            public E getElement(){return this.element;}
            public Cluster<E> getCluster(){return this.cluster;}
            public Node<E> getNext(){return next;}
            public Node<E> getPrev(){return prev;}


            //setters
            public void setElement(E elem){this.element=elem;}
            public void setCluster(Cluster<E> n){this.cluster=n;}
            public void setNext(Node<E> n){next=n;}
            public void setPrev(Node<E> n){prev=n;}
           


        @Override
        public String toString() {
            return "Node("+ this.element+ ")";
        }
            
            
            

}

class Vertex {
    
    public int vertexNumber;
    public String stationName;

    public Vertex(int vertexNumber, String stationName) {
        this.vertexNumber = vertexNumber;
        this.stationName = stationName;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Vertex other = (Vertex) obj;
        return this.vertexNumber == other.vertexNumber;
    }
    @Override
    public int hashCode() {
        return Integer.hashCode(vertexNumber);
    }
}

class Edge implements Comparable<Edge> {
    
     @Override
    public int compareTo(Edge other) {
        return Integer.compare(this.weight, other.weight);
    }

    public Vertex v1;
    public Vertex v2;
    public int weight;

    public Edge(Vertex v1, Vertex v2, int weight) {
        this.v1 = v1;
        this.v2 = v2;
        this.weight = weight;
    }

    
}

class Graph {
    
    public int numberOfVertices;
    public int numberOfEdges;
    public Vertex[] vertices;
    public Edge[] edges;
    public ArrayList<Integer> edgeWeights;

    public Graph(int numberOfVertices, int numberOfEdges, Vertex[] vertices, Edge[] edges) {
        this.numberOfVertices = numberOfVertices;
        this.numberOfEdges = numberOfEdges;
        this.vertices = vertices;
        this.edges = edges;
        this.edgeWeights = new ArrayList<>();
        
    }

    public Tree minimumSpanningTree(){
        
        Tree mst = new Tree(this);
        
            Arrays.sort(edges, Comparator.comparingInt(e -> e.weight));

            for (Edge e : edges) {
                mst.addEdge(e);
                if (mst.edges.size() == numberOfVertices - 1) break;
            }
            
        return mst;
    }

}

class Tree {
    public ArrayList<Edge> edges;
    public ArrayList<Vertex> vertices;
    public int totalWeight;
    public Graph graph;
    public Partition<Vertex> vertexPartition;
    public HashMap<Vertex, Node<Vertex>> vertexNodeMap = new HashMap<>();

    public Tree(Graph graph) {
        this.edges = new ArrayList<>();
        this.vertices = new ArrayList<>();
        this.totalWeight = 0;
        this.graph = graph;
        this.vertexPartition = new Partition<>();
        
        for (Vertex v : graph.vertices) {
            Node<Vertex> node = vertexPartition.makeCluster(v);
            vertexNodeMap.put(v, node);
        }
    }

    public boolean addEdge(Edge edge) {
        Node<Vertex> theNodeV1 = vertexNodeMap.get(edge.v1);
        Node<Vertex> theNodeV2 = vertexNodeMap.get(edge.v2);
        Cluster<Vertex> cluster1 = vertexPartition.find(theNodeV1).getCluster();
        Cluster<Vertex> cluster2 = vertexPartition.find(theNodeV2).getCluster();
        if (cluster1 != cluster2) {
            vertexPartition.union(theNodeV1, theNodeV2);
            this.edges.add(edge);
            this.vertices.add(vertices.size(), edge.v1);
            this.vertices.add(vertices.size(), edge.v2);
            this.totalWeight += edge.weight;
            return true;
        }
        return false;
    }
}

public class Main {

    public static void main (String[] args) {

      Graph graph; // the graph that will represent the subway network


      Scanner scanner = new Scanner(System.in); // Note that for Online Judge the input must be given in the standard I/O
            // to read from input files use the command 'java Main < test1.txt', test1.txt should be in the same folder
                                

      int nv, ne; 


      while (true) { // This loop repeats for each problem that is included in the same input file (until 0 0 is read)

      	nv=scanner.nextInt(); // read number of vertices
      	ne=scanner.nextInt(); // read number of edges
        // System.out.println(nv +" " + ne);
        if ((nv==0) & (ne==0)) break; // if both are zero it is indication to stop 
        graph = new Graph(nv,ne,new Vertex[nv],new Edge[ne]); // create a graph with nv vertices and ne edges
        

        ArrayList<String> vertexNames=new ArrayList<String>(); // reading vertex names into an Array List
      	for (int v=0; v<nv; v++) {
          String vName = scanner.next(); // here a vertex name is read
          vertexNames.add(vName);  
          graph.vertices[v] = new Vertex(v, vertexNames.get(v));
          // System.out.println(vName);
      	}

        // you should do something here to add the vertices to the graph
      
      	for (int e=0; e<ne; e++) {
          String v1Name = scanner.next(); // a vertex name that is one end of the edge
          String v2Name = scanner.next(); // a vertex name that is the other end of the edge
          int weight=scanner.nextInt(); // edge weight is given
         
          int v1Index = vertexNames.indexOf(v1Name);
          int v2Index = vertexNames.indexOf(v2Name);
          Vertex v1 = graph.vertices[v1Index];
          Vertex v2 = graph.vertices[v2Index];
          graph.edges[e] = new Edge(v1, v2, weight);
      	} 

        String home=scanner.next(); // here is the name of the vertex of Peter's home
        // System.out.println(home);

        Tree mst = graph.minimumSpanningTree();
        if(mst!=null && mst.edges.size() == nv - 1){
          int totalCost = 0;
          for(Edge edge : mst.edges){
            totalCost += edge.weight;
          }
          System.out.println(totalCost);
          continue;
        }

        // Below is a silly printout that no matter the input give the answer "Impossible"
        // You should substitute this to call your algorithms/methods that will produce the correct answer         

        System.out.println("Impossible");
        
      }
    scanner.close();
    //System.out.println("End of processing");


   }

}




    
