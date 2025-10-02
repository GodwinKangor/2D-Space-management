import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

/**
 * PS-2 provided code
 * A point quadtree: stores an element at a 2D position, with children at the subdivided quadrants
 * E extends Point2D to ensure whatever the PointQuadTree holds, it implements getX and getY
 *
 * @author Tim Pierson, Dartmouth CS10, Winter 2024, based on prior term code
 *  @author Ahmed Elmi
 *  @author Godwin Kangor
 *
 */
public class PointQuadtree<E extends Point2D> {
	private E point;							// the point anchoring this node
	private int x1, y1;							// upper-left corner of the region
	private int x2, y2;							// bottom-right corner of the region
	private PointQuadtree<E> c1, c2, c3, c4;	// children

	/**
	 * Initializes a leaf quadtree, holding the point in the rectangle
	 */
	public PointQuadtree(E point, int x1, int y1, int x2, int y2) {
		this.point = point;
		this.x1 = x1; this.y1 = y1; this.x2 = x2; this.y2 = y2;
	}

	// Getters
	public E getPoint() { return point; }
	public int getX1() { return x1; }
	public int getY1() { return y1; }
	public int getX2() { return x2; }
	public int getY2() { return y2; }

	/**
	 * Returns the child (if any) at the given quadrant, 1-4
	 * @param quadrant	1 through 4
	 * @return child for quadrant
	 */
	public PointQuadtree<E> getChild(int quadrant) {
		if (quadrant==1) return c1;
		if (quadrant==2) return c2;
		if (quadrant==3) return c3;
		if (quadrant==4) return c4;
		return null;
	}

	/**
	 * Returns whether there is a child at the given quadrant, 1-4
	 * @param quadrant	1 through 4
	 */
	public boolean hasChild(int quadrant) {
		return (quadrant==1 && c1!=null) || (quadrant==2 && c2!=null) || (quadrant==3 && c3!=null) || (quadrant==4 && c4!=null);
	}

	/**
	 * Inserts the point into the tree
	 */
	public void insert(E p2) {
		// TODO: YOUR CODE HERE
		if (p2.getX() < x1 || p2.getX() >= x2 || p2.getY() < y1 || p2.getY() >= y2) {
			System.out.println("Invalid insert at (" + p2.getX() + "," + p2.getY() + ")");
			return; // if not within bounds then return
		}
		insertIntoQuadTree(this, p2); // call the recursive function
	}


	/**
	 * Finds the number of points in the quadtree (including its descendants)
	 */
	public int size() {
		// TODO: YOUR CODE HERE
		int size = 1;
		for(int i = 1; i <= 4; i++) // checks every child
			if(getChild(i) != null) size += getChild(i).size();
		return size;
	}

	/**
	 * Builds a list of all the points in the quadtree (including its descendants)
	 * @return List with all points in the quadtree
	 */
	public List<E> allPoints() {
		// TODO: YOUR CODE HERE
		List<E> result = new ArrayList<E>();
		allpointsHelper(result); // recursive helper method
		return result;
	}

	/**
	 * Uses the quadtree to find all points within the circle
	 * @param cx	circle center x
	 * @param cy  	circle center y
	 * @param cr  	circle radius
	 * @return    	the points in the circle (and the qt's rectangle)
	 */
	public List<E> findInCircle(double cx, double cy, double cr) {
		// TODO: YOUR CODE HERE
		List<E> result = new ArrayList<E>();
		findInCircleHelper(result, cx, cy, cr);
		return result;

	}

	// TODO: YOUR CODE HERE for any helper methods
	public int getQuadrant(E p) {
		if(p.getX()>point.getX()&&p.getY()<=point.getY()) return 1;
		if(p.getX()<=point.getX()&&p.getY()<=point.getY()) return 2;
		if(p.getX()<=point.getX()&&p.getY()>point.getY()) return 3;
		return 4;

	}
	private void insertIntoQuadTree(PointQuadtree<E> tree, E p2) {
		int quad = tree.getQuadrant(p2); // get the quadrant of the point
		if (!tree.hasChild(quad)) { // if the quadrant has no child, add one
			if (quad == 1) tree.c1 = new PointQuadtree<E>(p2, (int) tree.point.getX(), tree.y1, tree.x2, (int) tree.point.getY());
			else if (quad == 2) tree.c2 = new PointQuadtree<E>(p2, tree.x1, tree.y1, (int) tree.point.getX(), (int) tree.point.getY());
			else if (quad == 3) tree.c3 = new PointQuadtree<E>(p2, tree.x1, (int) tree.point.getY(), (int) tree.point.getX(), tree.y2);
			else if (quad == 4) tree.c4 = new PointQuadtree<E>(p2, (int) tree.point.getX(), (int) tree.point.getY(), tree.x2, tree.y2);
		} else {
			// Recursive call on the appropriate child
			insertIntoQuadTree(tree.getChild(quad), p2);
		}
	}

	private void allpointsHelper(List<E> list) {
		list.add(point);
		for(int i = 1; i <= 4; i++)
			if(hasChild(i)) getChild(i).allpointsHelper(list);
	}
	private void findInCircleHelper(List<E> list, double cx, double cy, double cr) {
		if(Geometry.circleIntersectsRectangle(cx, cy, cr, x1, y1, x2, y2)) {
			if(Geometry.pointInCircle(point.getX(),point.getY(), cx, cy, cr)) { // adds point to list if in circle
				list.add(point);
			}
			for(int i = 1; i <= 4; i++)
				if(hasChild(i)) getChild(i).findInCircleHelper(list, cx, cy, cr); // recursively calls on children
		}
	}


}

