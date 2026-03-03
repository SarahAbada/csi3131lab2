import java.awt.*;     
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/*-----------------------------------------------------------
 *
 * This is the component onto which the diagram is displayed
 *
 * ----------------------------------------------------------*/

public class MBCanvas extends Canvas
{
   private MBGlobals mg;   // reference to global definitions
   private ExecutorService thpool = Executors.newFixedThreadPool(20);

   public MBCanvas(MBGlobals mGlob)
   {
	mg = mGlob;
        setSize(mg.pixeldim, mg.pixeldim);
   }

   public void paint(Graphics g)  // this method paints the canvas
   {
	   /* reset screen to blank */
        g.setColor(Color.white);
	g.fillRect(0,0,mg.pixeldim, mg.pixeldim);

	  /* Call method to add MandelBrot pattern */
	  /* Run MBCompute in this thread */
	Rectangle nrect = new Rectangle(0,0,mg.pixeldim,mg.pixeldim);
	findRectangles(nrect);
   }

   public void findRectangles(Rectangle mrect)
   {
      MBPaint mbp;
      Rectangle nrect;

      // Compute the maximum pixel values for hor (i) and vert (j) 
      int maxi = mrect.x + mrect.width;
      int maxj = mrect.y + mrect.height;

      // Only when the square is small enough do we fill
      if( (maxi - mrect.x) <= mg.minBoxSize)  
      {
            // Can now do the painting
	    mbp = new MBPaint(this, mg, mrect);
	    mbp.run();
	    return;
      }

            // recursiverly compute the four subquadrants
      int midw = mrect.width/2;
      int wover = mrect.width % 2;  // for widths not divisable by 2 
      int midh = mrect.height/2;
      int hover = mrect.height % 2;  // for heights not divisable by 2 

      	    // First quadrant
      Rectangle nrect1 = new Rectangle(mrect.x, mrect.y, midw, midh);
      //findRectangles(nrect); // Note executing recursive call
      MBThreadd mbt = new MBThreadd(this, mg, nrect1);
      mbt.start();

      	    // Second quadrant
      Rectangle nrect2 = new Rectangle(mrect.x+midw, mrect.y, midw+wover, midh);
      //findRectangles(nrect); // Note executing recursive call
      mbt = new MBThreadd(this, mg, nrect2);
      mbt.start();

      	    // Third quadrant
      Rectangle nrect3 = new Rectangle(mrect.x, mrect.y+midh, midw, midh+hover);
      //findRectangles(nrect); // Note executing recursive call
      mbt = new MBThreadd(this, mg, nrect3);
      mbt.start();

      	    // Fourth quadrant
      Rectangle nrect4 = new Rectangle(mrect.x+midw, mrect.y+midh, midw+wover, midh+hover);
      //findRectangles(nrect); // Note executing recursive call
      mbt = new MBThreadd(this, mg, nrect4);
      mbt.start();
   }

}


class MBThreadd extends Thread {
    private MBCanvas mbc;
    private MBGlobals mg;
    private Rectangle mrect;

    public MBThreadd(MBCanvas mcanv, MBGlobals mGlob, Rectangle mrect) {
        mbc = mcanv;
        mg = mGlob;
        this.mrect = mrect;
    }

    public void run() {
        // Instead of MBPoint, call the recursive method back on the canvas
        mbc.findRectangles(mrect); 
    }
}
