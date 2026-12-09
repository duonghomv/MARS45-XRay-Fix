package mars.tools;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.PointerInfo;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.font.FontRenderContext;
import java.awt.font.TextLayout;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Observable;
import java.util.Vector;

import javax.imageio.ImageIO;
import javax.swing.Action;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
//import java.util.Timer;
import javax.swing.event.InternalFrameEvent;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import mars.Globals;
import mars.ProgramStatement;
import mars.mips.hardware.AccessNotice;
import mars.mips.hardware.AddressErrorException;
import mars.mips.hardware.Memory;
import mars.mips.hardware.MemoryAccessNotice;
import mars.mips.hardware.RegisterFile;
import mars.util.Binary;
import mars.venus.RunAssembleAction;
import mars.venus.RunBackstepAction;
import mars.venus.RunStepAction;
import mars.venus.VenusUI;

public class MipsXray extends AbstractMarsToolAndApplication{
	private static final long serialVersionUID = -1L;
    private static String heading =  "MIPS X-Ray - Animation of MIPS Datapath";
	private static String version = " Version 2.0";
	
	protected Graphics g;   

	protected JLabel label; 
	private Container painel = this.getContentPane();
	private DatapathAnimation datapathAnimation;   //class panel that runs datapath animation.

    private GraphicsConfiguration gc;
    private BufferedImage datapath;
    private String instructionBinary; 
    
    //Components to add menu bar in the plugin window.
    private JButton  Assemble,  Step, runBackStep;
    private Action runAssembleAction, runStepAction, runBackstepAction;
    
    private VenusUI mainUI;
    private JToolBar toolbar;

    
    public MipsXray(String title, String heading) {
        super(title,heading);
     }
   	 
   	 /**
   	  *  Simple constructor, likely used by the MipsXray menu mechanism
   	  */
      public MipsXray() {
        super (heading+", "+version, heading);
     }
   		 
   		 
      /**
   	  *  Required method to return Tool name.  
   	  *  @return  Tool name.  MARS will display this in menu item.
   	  */
      public String getName() {
        return "MIPS X-Ray";
     }

      /**
    	  *  Overrides default method, to provide a Help button for this tool/app.
    	  */
        protected JComponent getHelpComponent() {
          final String helpContent = 
                              "This plugin is used to visualizate the behavior of mips processor using the default datapath. \n"+
                              "It reads the source code instruction and generates an animation representing the inputs and \n"+
             						"outputs of functional blocks and the interconnection between them.  The basic signals \n"+
             						"represented are, control signals, opcode bits and data of functional blocks.\n"+
             						"\n"+
             						"Besides the datapath representation, information for each instruction is displayed below\n"+
             						"the datapath. That display includes opcode value, with the correspondent colors used to\n"+
             						"represent the signals in datapath, mnemonic of the instruction processed at the moment, registers\n"+
             						"used in the instruction and a label that indicates the color code used to represent control signals\n" +
             						"\n"+
										"To see the datapath of register bank and control units click inside the functional unit.\n\n" +
             						"Version 2.0\n" + 
             						"Developed by M�rcio Roberto, Guilherme Sales, Fabr�cio Vivas, Fl�vio Cardeal and F�bio L�cio\n" +
             						"Contact Marcio Roberto at marcio.rdaraujo@gmail.com with questions or comments.\n"
             						;
          JButton help = new JButton("Help");
          help.addActionListener(
                 new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                      JOptionPane.showMessageDialog(theWindow, helpContent);
                   }
                });		
          return help;  
       }
     /**
   	 *  Implementation of the inherited abstract method to build the main 
   	 *  display area of the GUI.  It will be placed in the CENTER area of a 
   	 *  BorderLayout.  The title is in the NORTH area, and the controls are 
   	 *  in the SOUTH area.
   	 */
      protected JComponent buildAnimationSequence(){
   	   JPanel image =  new JPanel(new GridBagLayout());
   	   return image;
      }

      // Insert image in the panel and configure the parameters to run animation.
      protected JComponent buildMainDisplayArea() {
   	   mainUI = Globals.getGui();
   	   this.createActionObjects();
   	   toolbar= this.setUpToolBar();
   	  
//   	   JPanel jp = new JPanel(new FlowLayout(FlowLayout.LEFT));
   	    GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
   	    gc = ge.getDefaultScreenDevice().getDefaultConfiguration();
   	    try {
   			  BufferedImage im =  ImageIO.read( 
   					  getClass().getResource(Globals.imagesPath+"datapath.png") );
   	
   		       int transparency = im.getColorModel().getTransparency();
   		       datapath =  gc.createCompatibleImage( im.getWidth(), im.getHeight(),
   				                        transparency );
   		     	 
   		       Graphics2D g2d = datapath.createGraphics();  // graphics context
   		       g2d.drawImage(im,0,0,null);
   		       drawPcSelectWiring(g2d);
   		       g2d.dispose();
   		      
   	     } 
   	     catch(IOException e) {
   	       System.out.println("Load Image error for " +
   	    		   getClass().getResource(Globals.imagesPath+"datapath.png") + ":\n" + e); 
   	       		   e.printStackTrace();
   	     }
   	     System.setProperty("sun.java2d.translaccel", "true"); 
            ImageIcon icon = new ImageIcon(datapath);
            
            JLabel label = new JLabel(icon);                
            painel.add(label, BorderLayout.WEST);
            painel.add(toolbar, BorderLayout.NORTH);
   	     this.setResizable(false); 
   	     return (JComponent) painel;
    }
      
      protected JComponent buildMainDisplayArea(String figure) {
      	   mainUI = Globals.getGui();
      	   this.createActionObjects();
      	   toolbar= this.setUpToolBar();
      	  
//      	   JPanel jp = new JPanel(new FlowLayout(FlowLayout.LEFT));
      	    GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
      	    gc = ge.getDefaultScreenDevice().getDefaultConfiguration();
      	    try {
      			  BufferedImage im =  ImageIO.read( 
      					  getClass().getResource(Globals.imagesPath+figure) );
      	
      		       int transparency = im.getColorModel().getTransparency();
      		       datapath =  gc.createCompatibleImage( im.getWidth(), im.getHeight(),
      				                        transparency );
      		     	 
      		       Graphics2D g2d = datapath.createGraphics();  // graphics context
      		       g2d.drawImage(im,0,0,null);
      		       g2d.dispose();
      		      
      	     } 
      	     catch(IOException e) {
      	       System.out.println("Load Image error for " +
      	    		   getClass().getResource(Globals.imagesPath+figure) + ":\n" + e); 
      	       		   e.printStackTrace();
      	     }
      	     System.setProperty("sun.java2d.translaccel", "true"); 
               ImageIcon icon = new ImageIcon(getClass().getResource(Globals.imagesPath+figure));
               Image im = icon.getImage();
               icon = new ImageIcon(im);
               
               JLabel label = new JLabel(icon);                
               painel.add(label, BorderLayout.WEST);
               painel.add(toolbar, BorderLayout.NORTH);
      	     this.setResizable(false); 
      	     return (JComponent) painel;
       }  
    
    // Connect the branch gate to the first PC multiplexer and Jump to the second.
    // These two connections replace the crossed controls in the background image.
    private static void drawPcSelectWiring(Graphics2D graphics) {
        graphics.setColor(Color.WHITE);
        graphics.fillRect(782, 191, 41, 6);
        graphics.fillRect(778, 195, 6, 14);
        graphics.setColor(new Color(40, 40, 40));
        graphics.drawLine(744, 193, 780, 193);
        graphics.drawLine(780, 148, 780, 193);
        graphics.drawLine(778, 210, 824, 210);
        graphics.drawLine(824, 193, 824, 210);
    }

   	protected void addAsObserver() {
   		addAsObserver(Memory.textBaseAddress, Memory.textLimitAddress);
   	}
   	
   	//Function that gets the current instruction in memory and start animation with the selected instruction.
   	protected void processMIPSUpdate(Observable resource, AccessNotice notice) {

   		if (!notice.accessIsFromMIPS()) return;
   		if (notice.getAccessType() != AccessNotice.READ) return;
   		MemoryAccessNotice man = (MemoryAccessNotice) notice;
   		int currentAdress = man.getAddress();
		
   		
   		try {

            ProgramStatement stmt = Memory.getInstance().getStatementNoNotify(currentAdress);
   			if(stmt == null){
   				return;
   			}

            instructionBinary = Binary.intToBinaryString(stmt.getBinaryStatement());
            if (datapathAnimation != null) {
                datapathAnimation.stopAnimation();
            }
   			
   			painel.removeAll();
   			datapathAnimation = new DatapathAnimation(stmt);
   			this.createActionObjects();
   			toolbar= this.setUpToolBar();
   			painel.add(toolbar, BorderLayout.NORTH);
   			painel.add(datapathAnimation, BorderLayout.WEST);
   			datapathAnimation.startAnimation();
            painel.revalidate();
            painel.repaint();

   		} catch (AddressErrorException e) {
   			e.printStackTrace();
   		}
   		
   		
   	}

   	public void updateDisplay(){
   		this.repaint();
   	}
   	
   	//set the tool bar that controls the step in a time instruction running.
       private JToolBar setUpToolBar() {
           JToolBar toolBar = new JToolBar();
           Assemble = new JButton(runAssembleAction);
           Assemble.setText(""); 
           runBackStep = new JButton(runBackstepAction);
           runBackStep.setText(""); 
           
           Step = new JButton(runStepAction);
           Step.setText("");      	
           toolBar.add(Assemble);
           toolBar.add(Step);

           return toolBar;     
       }
       
       //set action in the menu bar.
       private void createActionObjects() {
           Toolkit tk = Toolkit.getDefaultToolkit();
           Class cs = this.getClass();
           try{
               runAssembleAction = new RunAssembleAction("Assemble",  
                       new ImageIcon(tk.getImage(cs.getResource(Globals.imagesPath+"Assemble22.png"))),
   							  "Assemble the current file and clear breakpoints", new Integer(KeyEvent.VK_A),
   							  KeyStroke.getKeyStroke( KeyEvent.VK_F3, 0), 
   							  mainUI);			

               runStepAction = new RunStepAction("Step", 
                       new ImageIcon(tk.getImage(cs.getResource(Globals.imagesPath+"StepForward22.png"))),
   							  "Run one step at a time", new Integer(KeyEvent.VK_T),
   							  KeyStroke.getKeyStroke( KeyEvent.VK_F7, 0),
   							  mainUI);	
               runBackstepAction = new RunBackstepAction("Backstep", 
                       new ImageIcon(tk.getImage(cs.getResource(Globals.imagesPath+"StepBack22.png"))),
   							  "Undo the last step", new Integer(KeyEvent.VK_B),
   							  KeyStroke.getKeyStroke( KeyEvent.VK_F8, 0), 
   							  mainUI);		
           }
           catch(Exception e){
               System.out.println("Internal Error: images folder not found, or other null pointer exception while creating Action objects");
               e.printStackTrace();
               System.exit(0);
           }
       }


class Vertex {
	private int numIndex;
   	private int init;
   	private int end;
   	private int current;
   	private String name;
   	public static final int movingUpside = 1;
   	public static final int movingDownside = 2;
   	public static final int movingLeft = 3;
   	public static final int movingRight = 4;
   	public int direction;
   	public int oppositeAxis;
   	private boolean isMovingXaxis;
   	private Color color;
   	private boolean first_interaction;
   	private boolean active;
   	private boolean isText;
   	private ArrayList<Integer> targetVertex;
   	
   	public Vertex(int index, int init, int end, String name, int oppositeAxis, boolean isMovingXaxis, 
   			String listOfColors, String listTargetVertex, boolean isText){
   		this.numIndex = index;
   		this.init = init;
   		this.current = this.init;
   		this.end = end; 
   		this.name = name;
   		this.oppositeAxis = oppositeAxis;
   		this.isMovingXaxis = isMovingXaxis;
   		this.first_interaction = true;
   		this.active = false;
   		this.isText = isText;
   		this.color = new Color(0,153,0);
   		if(isMovingXaxis == true){
   			if( init < end)
   				direction = movingLeft;
   			else 
   				direction = movingRight;
   			
   		}
   		else{
   			if( init < end)
   				direction = movingUpside;
   			else 
   				direction = movingDownside;
   		}
   		String[] list =  listTargetVertex.split("#");
   		targetVertex = new ArrayList<Integer>();
   		for(int i = 0; i < list.length; i++){
   			targetVertex.add(Integer.parseInt(list[i]));
   		//	System.out.println("Adding " + i + " " +  Integer.parseInt(list[i])+ " in target");
   		}
   		String[] listColor =  listOfColors.split("#");
   		this.color = new Color(Integer.parseInt(listColor[0]) , Integer.parseInt(listColor[1]),  Integer.parseInt(listColor[2]) );
   	}
 	
   	public int getDirection(){
   		return direction;
   	}
   	
	public boolean isText(){
   		return this.isText;
   	}


	public ArrayList<Integer> getTargetVertex() {
		return targetVertex;
	}

	public int getNumIndex() {
		return numIndex;
	}
	public void setNumIndex(int numIndex) {
		this.numIndex = numIndex;
	}
	public int getInit() {
		return init;
	}
	public void setInit(int init) {
		this.init = init;
	}
	public int getEnd() {
		return end;
	}
	public void setEnd(int end) {
		this.end = end;
	}
	public int getCurrent() {
		return current;
	}
	public void setCurrent(int current) {
		this.current = current;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public int getOppositeAxis() {
		return oppositeAxis;
	}
	public void setOppositeAxis(int oppositeAxis) {
		this.oppositeAxis = oppositeAxis;
	}
	public boolean isMovingXaxis() {
		return isMovingXaxis;
	}
	public void setMovingXaxis(boolean isMovingXaxis) {
		this.isMovingXaxis = isMovingXaxis;
	}
	public Color getColor() {
		return color;
	}
	public void setColor(Color color) {
		this.color = color;
	}
	public boolean isFirst_interaction() {
		return first_interaction;
	}
	public void setFirst_interaction(boolean first_interaction) {
		this.first_interaction = first_interaction;
	}
	public boolean isActive() {
		return active;
	}
	public void setActive(boolean active) {
		this.active = active;
	}
}


//Internal class that set the parameters value, control the basic behavior of the animation , and execute the animation of the 
//selected instruction in memory.
class DatapathAnimation extends JPanel
	implements ActionListener, MouseListener {
	/**
	 * 
	 */
	 private static final long serialVersionUID = -2681757800180958534L;

	 //config variables
	 private int PERIOD = 5;    // velocity of frames in ms
	 private static final int PWIDTH = 1000;     // size of this panel
	 private static final int PHEIGHT = 574;
	 private DecimalFormat df;
	 
	 private int counter;			//verify then remove.
	 private boolean justStarted; 	//flag to start movement


	 private int indexX;	//counter of screen position
	 private int indexY;
	 private boolean xIsMoving, yIsMoving; 		//flag for mouse movement.
	 	 
	 

//	 private Vertex[][] inputGraph;
	 private Vector<Vector<Vertex>>  outputGraph;
	 private ArrayList<Vertex> vertexList;
	 private ArrayList<Vertex> vertexTraversed;
	 //Screen Label variables
	 
     private final String instructionCode;
     private final String instructionText;
     private final String mnemonic;
     private final int opcode;
     private final boolean branchTaken;
     private Timer time;
	 
	 private int countRegLabel;
	 private int countALULabel;
	 private int countPCLabel;
	 
	 //Colors variables
	 private Color green1 = new Color(0,153,0);
	 private Color green2 = new Color( 0,77,0);
	 private Color yellow2 = new Color(185,182,42);
	 private Color orange1 = new Color(255,102,0);
	 private Color orange = new Color(119,34,34);
	 private Color blue2 = new Color(0,153,255);
	 
	 private int register = 1;
	 private int control = 2;
	 private int aluControl = 3;
	 private int alu = 4;
	 private int currentUnit;
	 private Graphics2D g2d;
	 
	 
	 private BufferedImage datapath;

	 public void mousePressed(MouseEvent e) {
		 	PointerInfo a = MouseInfo.getPointerInfo();
		 //	System.out.println("olha, capturado x=" + a.getLocation().getX() + " y = " + a.getLocation().getY());
	    }
	 
	 public DatapathAnimation(ProgramStatement statement) {
         int word = statement.getBinaryStatement();
         instructionCode = Binary.intToBinaryString(word);
         opcode = word >>> 26;
         branchTaken = isBranch() && branchCondition(
                 RegisterFile.getValue((word >>> 21) & 31),
                 RegisterFile.getValue((word >>> 16) & 31));
         instructionText = statement.getPrintableBasicAssemblyStatement();
         mnemonic = statement.getInstruction() == null ? "?" : statement.getInstruction().getName();
		 setBackground(Color.white);
		 setPreferredSize( new Dimension(PWIDTH, PHEIGHT) );

		 // load and initialise the images
		 initImages();
		  
		 vertexList = new ArrayList<Vertex>();
		 counter = 0;
		 justStarted = true;
		 countRegLabel = 400;
		 countALULabel = 380;
		 countPCLabel = 380;
		 importXmlDatapathMap("/MipsXRayOpcode.xml", "datapath_map");
		 addMouseListener(this);

		 

	 } // end of ImagesTests()

     private boolean isBranch() {
         return opcode >= 4 && opcode <= 7;
     }

     private boolean branchCondition(int rs, int rt) {
         switch (opcode) {
             case 4: return rs == rt;   // beq
             case 5: return rs != rt;   // bne
             case 6: return rs <= 0;    // blez
             case 7: return rs > 0;     // bgtz
             default: return false;
         }
     }

     private String instructionType() {
         switch (opcode) {
             case 0: return "REGISTER";
             case 2: case 3: return "JUMP";
             case 4: case 5: case 6: case 7: return "BRANCH";
             default:
                 if (opcode >= 32 && opcode <= 39) return "LOAD";
                 if (opcode >= 40 && opcode <= 47) return "STORE";
                 return "IMMEDIATE";
         }
     }

     private String colorColumn() {
         String type = instructionType();
         if ("REGISTER".equals(type)) return "color_Rtype";
         if ("JUMP".equals(type)) return "color_Jtype";
         if ("IMMEDIATE".equals(type)) return "color_Itype";
         return "color_" + type + "type";
     }

     private String wireColor(Element color) {
         if (isBranch() && !branchTaken && color.hasAttribute("not-taken")) {
             return color.getAttribute("not-taken");
         }
         if (opcode == 15 && color.hasAttribute("lui")) {
             return color.getAttribute("lui");
         }
         return color.getTextContent();
     }

     private String wireTargets(Element wire) {
         boolean jump = opcode == 2 || opcode == 3;
         String input = wire.getAttribute("pc-input");
         if (("sequential".equals(input) && (jump || branchTaken))
                 || ("branch".equals(input) && !branchTaken)
                 || ("jump".equals(input) && !jump)
                 || ("branch-mux".equals(input) && jump)) {
             return "0";
         }
         return wire.getTextContent();
     }

	 //import the parameters of the animation on datapath
	 public void importXmlDatapathMap(String xmlName, String elementTree){
		 DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
			dbf.setNamespaceAware(false);
			DocumentBuilder docBuilder;
			try {
				docBuilder = dbf.newDocumentBuilder();
				Document doc = docBuilder.parse(getClass().getResource(xmlName).toString());
				Element root = doc.getDocumentElement();
				Element datapath_mapItem;
				NodeList index_vertex,  name, init, end,color, other_axis, isMovingXaxis, targetVertex, sourceVertex, isText ;
					NodeList datapath_mapList = root.getElementsByTagName(elementTree);
				for(int i = 0; i < datapath_mapList.getLength(); i++){ //extract the vertex of the xml input and encapsulate into the vertex object
					datapath_mapItem =  (Element)datapath_mapList.item(i);
					index_vertex = datapath_mapItem.getElementsByTagName("num_vertex");
					name = datapath_mapItem.getElementsByTagName("name");
					init = datapath_mapItem.getElementsByTagName("init");
					end = datapath_mapItem.getElementsByTagName("end");
					color = datapath_mapItem.getElementsByTagName(colorColumn());
					other_axis = datapath_mapItem.getElementsByTagName("other_axis");
					isMovingXaxis = datapath_mapItem.getElementsByTagName("isMovingXaxis");
					targetVertex = datapath_mapItem.getElementsByTagName("target_vertex");
					isText = datapath_mapItem.getElementsByTagName("is_text");
					
					for(int j= 0; j < index_vertex.getLength(); j++){
						Vertex vert = new Vertex(Integer.parseInt(index_vertex.item(j).getTextContent()), Integer.parseInt(init.item(j).getTextContent()),
								Integer.parseInt(end.item(j).getTextContent()), name.item(j).getTextContent(), Integer.parseInt(other_axis.item(j).getTextContent()),
								Boolean.parseBoolean(isMovingXaxis.item(j).getTextContent()), wireColor((Element) color.item(j)), wireTargets((Element) targetVertex.item(j)), Boolean.parseBoolean(isText.item(j).getTextContent()));
						vertexList.add(vert);
					}
				}
				//loading matrix of control of vertex.
				outputGraph = new Vector<Vector<Vertex>>();
				vertexTraversed = new ArrayList<Vertex>();
				int size = vertexList.size();
				Vertex vertex;
				ArrayList<Integer> targetList;
				for(int i = 0; i < vertexList.size(); i++){
					vertex = vertexList.get(i);
					targetList = vertex.getTargetVertex();
					Vector<Vertex> vertexOfTargets = new Vector<Vertex>();
					for(int k = 0; k < targetList.size(); k++){
						vertexOfTargets.add(vertexList.get(targetList.get(k)));
					}
					outputGraph.add(vertexOfTargets); 	
				}
				for(int i=0; i< outputGraph.size(); i++){
					Vector<Vertex> vert = outputGraph.get(i);
				}
				
				vertexList.get(0).setActive(true);
				vertexTraversed.add(vertexList.get(0));
			}
			 catch (Exception e) {
					e.printStackTrace();
				}
			
	 } 
	 
     public void setUpInstructionInfo(Graphics2D graphics) {
         FontRenderContext context = graphics.getFontRenderContext();
         Font title = new Font("Verdana", Font.BOLD, 25);
         Font label = new Font("Verdana", Font.PLAIN, 10);
         Font value = new Font("Digital-7", Font.PLAIN, 15);
         String type = instructionType();
         TextLayout heading = new TextLayout(type + " TYPE INSTRUCTION", title, context);
         graphics.setColor(Color.BLACK);
         heading.draw(graphics, (PWIDTH - heading.getAdvance()) / 2, 30);

         drawField(graphics, label, value, "opcode", 0, 6, 25, Color.MAGENTA);
         if ("JUMP".equals(type)) {
             drawField(graphics, label, value, "address", 6, 32, 95, Color.ORANGE);
         } else {
             drawField(graphics, label, value, "rs", 6, 11, 90, Color.GREEN);
             drawField(graphics, label, value, "rt", 11, 16, 145, Color.BLUE);
             if ("REGISTER".equals(type)) {
                 drawField(graphics, label, value, "rd", 16, 21, 210, Color.CYAN);
                 drawField(graphics, label, value, "shamt", 21, 26, 270, Color.BLACK);
                 drawField(graphics, label, value, "function", 26, 32, 330, orange1);
             } else {
                 drawField(graphics, label, value, "Immediate", 16, 32, 200, Color.CYAN);
             }
         }

         graphics.setColor(Color.RED);
         new TextLayout("Control Signals", label, context).draw(graphics, 25, 440);
         new TextLayout("Active", value, context).draw(graphics, 25, 455);
         new TextLayout("Instruction", label, context).draw(graphics, 25, 480);
         graphics.setColor(Color.GRAY);
         new TextLayout("Inactive", value, context).draw(graphics, 75, 455);
         graphics.setColor(Color.BLACK);
         if (!instructionText.trim().isEmpty()) {
             new TextLayout(instructionText, value, context).draw(graphics, 25, 500);
         }
         new TextLayout("To see details of control units and register bank click inside the functional block",
                 value, context).draw(graphics, 400, 550);
     }

     private void drawField(Graphics2D graphics, Font label, Font value, String name,
             int start, int end, int x, Color color) {
         FontRenderContext context = graphics.getFontRenderContext();
         graphics.setColor(Color.RED);
         new TextLayout(name, label, context).draw(graphics, x, 530);
         graphics.setColor(color);
         new TextLayout(instructionCode.substring(start, end), value, context).draw(graphics, x, 550);
     }

     public void startAnimation() {
         time = new Timer(PERIOD, this);
         time.start();
     }

     public void stopAnimation() {
         if (time != null) time.stop();
     }

	 //initialize the image of datapath.
	 private void initImages(){
		 try {
			 BufferedImage im =  ImageIO.read( 
					 getClass().getResource(Globals.imagesPath+"datapath.png") );

			 datapath = new BufferedImage(im.getWidth(), im.getHeight(), BufferedImage.TYPE_INT_ARGB);
			 g2d = datapath.createGraphics();
			 g2d.drawImage(im,0,0,null);
             drawPcSelectWiring(g2d);
             if (isBranch() && opcode != 4) {
                 // These instructions use a different ALU comparison from beq.
                 g2d.setColor(new Color(datapath.getRGB(637, 332)));
                 g2d.fillRect(636, 332, 27, 11);
                 g2d.setColor(Color.BLACK);
                 g2d.setFont(new Font("SansSerif", Font.PLAIN, 8));
                 g2d.drawString("COND", 636, 340);
             }
			 g2d.dispose();
		 } 
		 catch(IOException e) {
			 System.out.println("Load Image error for " +
					 getClass().getResource(Globals.imagesPath+"datapath.png") + ":\n" + e); 
		 }
	 } 

	 
	 public void actionPerformed(ActionEvent e)
	 // triggered by the timer: update, repaint
	 { 
		 if (justStarted)   
			 justStarted = false;
		 if(xIsMoving)
			 indexX++;
		 if(yIsMoving)
			 indexY--;
		 repaint(); 
	 } 


	 public void paintComponent(Graphics g)
	 {
		 super.paintComponent(g);
		 g2d = (Graphics2D)g.create(); 
		 // use antialiasing
		 g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
				 RenderingHints.VALUE_ANTIALIAS_ON);
		 // smoother (and slower) image transformations  (e.g. for resizing)
		 g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
				 RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		 drawImage(g2d, datapath, 0,0,null);
		 executeAnimation();
         if (time != null && vertexTraversed.stream().noneMatch(Vertex::isActive)) {
             time.stop();
         }
		 counter = (counter + 1)% 100;
		 g2d.dispose();
		 
	 } 

	 private void drawImage(Graphics2D g2d, BufferedImage im, int x, int y,Color c){ 
		 if (im == null) {
			 g2d.setColor(c);
			 g2d.fillOval(x, y, 20, 20);
			 g2d.setColor(Color.black);
			 g2d.drawString("   ", x, y);
		 }
		 else
			 g2d.drawImage(im, x, y, this);
	 } 

	//draw lines.
	 //method to draw the lines that run from left to right.
	 public void printTrackLtoR(Vertex v){
		 int size;
		 int[] track;
		 size = v.getEnd() - v.getInit();
		 track =  new int[size];
		 for(int i = 0; i < size; i++)
			 track[i] = v.getInit()+i;
		 if(v.isActive() == true){
			 	v.setFirst_interaction(false);
				for(int i = 0; i < size; i++){
					if(track[i] <= v.getCurrent()){
						g2d.setColor(v.getColor());  
						g2d.fillRect(track[i], v.getOppositeAxis(), 3, 3);
					}
				}	
				if (v.getCurrent() == track[size-1])
					v.setActive(false);
				v.setCurrent(v.getCurrent()+1);	
		 }
		  else if(v.isFirst_interaction() == false){
				 for(int i = 0; i < size ; i++){
					 g2d.setColor(v.getColor());  
					 g2d.fillRect(track[i],v.getOppositeAxis(),  3, 3);
				 }	
		 }
		
	 }

	 //method to draw the lines that run from right to left.
	 //public boolean printTrackRtoL(int init, int end ,int currentIndex, Graphics2D g2d, Color color, int otherAxis, 
	//		 boolean active, boolean firstInteraction){
	public void printTrackRtoL(Vertex v){
		int size;
		int[] track;
		size = v.getInit() - v.getEnd();
		track =  new int[size];
		
		for(int i = 0; i < size; i++)
			track[i] = v.getInit()-i; 

		if(v.isActive() == true){
			v.setFirst_interaction(false);
			for(int i = 0; i < size; i++){
				if(track[i] >= v.getCurrent()){
					g2d.setColor(v.getColor());  
					g2d.fillRect(track[i], v.getOppositeAxis(), 3, 3);
				}
			}
			if (v.getCurrent() == track[size-1])
				v.setActive(false);
			
			v.setCurrent(v.getCurrent()-1);	
		 }
		 else if(v.isFirst_interaction() == false){
				for(int i = 0; i < size ; i++){
					g2d.setColor(v.getColor());  
					g2d.fillRect(track[i],v.getOppositeAxis(),  3, 3);
				 }
		 }
	 }

	 //method to draw the lines that run from down to top.
	// public boolean printTrackDtoU(int init, int end ,int currentIndex, Graphics2D g2d, Color color, int otherAxis, 
	//		 boolean active, boolean firstInteraction){
	 public void printTrackDtoU(Vertex v){	 
		 int size;
		 int[] track;

		 if(v.getInit() > v.getEnd()){
			 size = v.getInit() - v.getEnd();
			 track =  new int[size];
			 for(int i = 0; i < size; i++)
				 track[i] = v.getInit()-i;
		 }
		 else{
			 size = v.getEnd() - v.getInit();
			 track =  new int[size];
			 for(int i = 0; i < size; i++)
				 track[i] = v.getInit()+i;
		 }

		if(v.isActive() == true){
			 v.setFirst_interaction(false);
			 for(int i = 0; i < size; i++){
				 if(track[i] >= v.getCurrent()){
					 g2d.setColor(v.getColor());  
					 g2d.fillRect(v.getOppositeAxis(), track[i], 3, 3);	
				 }
			 }
			 if (v.getCurrent() == track[size-1])
				 v.setActive(false);
			 v.setCurrent(v.getCurrent()-1);	

		 }
		  else if(v.isFirst_interaction() == false){
				 for(int i = 0; i < size; i++){
					 g2d.setColor(v.getColor());  
					 g2d.fillRect(v.getOppositeAxis(), track[i], 3, 3);
				 }
		 }
	 }
	 //method to draw the lines that run from top to down.
	// public boolean printTrackUtoD(int init, int end ,int currentIndex, Graphics2D g2d, Color color, int otherAxis, 
	//		 boolean active,  boolean firstInteraction){
	 public void printTrackUtoD(Vertex v){
		 	 
		 int size;
		 int[] track;
		 size = v.getEnd() - v.getInit();
		 track =  new int[size];
		 
		 for(int i = 0; i < size; i++)
			 track[i] = v.getInit()+i;

		 if(v.isActive() == true){
			 v.setFirst_interaction(false);
			 for(int i = 0; i < size; i++){
				 if(track[i] <= v.getCurrent()){
					 g2d.setColor(v.getColor());  
					 g2d.fillRect(v.getOppositeAxis(), track[i], 3, 3);	
				 }
				 	
			 }
			 if (v.getCurrent() == track[size-1]) 
				 v.setActive(false);
			 v.setCurrent(v.getCurrent()+1);
		 }
		  else if(v.isFirst_interaction() == false){
				 for(int i = 0; i < size; i++){
					 g2d.setColor(v.getColor());  
					 g2d.fillRect(v.getOppositeAxis(), track[i], 3, 3);
				 }
		 }
	 }
	
	 public void printTextDtoU(Vertex v){	 
		 int size;
		 int[] track;
		 FontRenderContext frc = g2d.getFontRenderContext();
		 
		 TextLayout actionInFunctionalBlock = new TextLayout(v.getName(), new Font("Verdana", Font.BOLD, 13), frc);
		 g2d.setColor(Color.RED);
		
		 if(instructionCode.substring(0,6).matches("101[0-1][0-1][0-1]")
				 &&!instructionCode.substring(0,6).matches("0001[0-1][0-1]")
				 	&&!instructionCode.substring(0,6).matches("00001[0-1]")){//load instruction
			 actionInFunctionalBlock = new TextLayout(" ", new Font("Verdana", Font.BOLD, 13), frc);
		 }
         if ("ALUVALUE".equals(v.getName())) {
             String operation = opcode == 15 ? "imm << 16" : mnemonic;
             actionInFunctionalBlock = new TextLayout(operation, new Font("Verdana", Font.BOLD, 13), frc);
         }
         if ("PC+4".equals(v.getName())) {
             String destination = opcode == 2 || opcode == 3 ? "JUMP" : branchTaken ? "PC+4+OFFSET" : "PC+4";
             actionInFunctionalBlock = new TextLayout(destination, new Font("Verdana", Font.BOLD, 13), frc);
         }

		 if(v.getName().equals("WRITING")){
			 if(!instructionCode.substring(0,6).matches("100[0-1][0-1][0-1]"))
				 actionInFunctionalBlock = new TextLayout(" ", new Font("Verdana", Font.BOLD, 13), frc); 
		 }
		 if(v.isActive() == true){
			 v.setFirst_interaction(false);		 
			 actionInFunctionalBlock.draw(g2d, v.getOppositeAxis(), v.getCurrent());	
			 if (v.getCurrent() == v.getEnd())
				 v.setActive(false);
			 v.setCurrent(v.getCurrent()-1);	
		 }


	 }

	 //set and execute the information about the current position of each line of information in the animation,
	 //verifies the previous status of the animation and increment the position of each line that interconnect the unit function.
	 private void executeAnimation(){
		 setUpInstructionInfo(g2d);
		 Vertex vert;
		 for(int i = 0; i < vertexTraversed.size(); i++){
			 vert = vertexTraversed.get(i);
			 if(vert.isMovingXaxis == true){
				 if(vert.getDirection() == vert.movingLeft){
					 printTrackLtoR(vert);
					 if(vert.isActive() == false){
						 int j = vert.getTargetVertex().size();
						 Vertex tempVertex;
						 for(int k = 0; k < j; k++){
							 tempVertex = outputGraph.get(vert.getNumIndex()).get(k);
							 Boolean hasThisVertex = false;
							 for(int m = 0 ; m < vertexTraversed.size(); m++){
								 if(tempVertex.getNumIndex() == vertexTraversed.get(m).getNumIndex())
									 hasThisVertex = true;
							 }
							 if(hasThisVertex == false){
								 outputGraph.get(vert.getNumIndex()).get(k).setActive(true);
								 vertexTraversed.add( outputGraph.get(vert.getNumIndex()).get(k));
							 } 
						 }
					 }					 
				 }
				 else{
					 printTrackRtoL(vert);
					 if(vert.isActive() == false){
						 int j = vert.getTargetVertex().size();
						 Vertex tempVertex;
						 for(int k = 0; k < j; k++){
							 tempVertex = outputGraph.get(vert.getNumIndex()).get(k);
							 Boolean hasThisVertex = false;
							 for(int m = 0 ; m < vertexTraversed.size(); m++){
								 if(tempVertex.getNumIndex() == vertexTraversed.get(m).getNumIndex())
									 hasThisVertex = true;
							 }
							 if(hasThisVertex == false){
								 outputGraph.get(vert.getNumIndex()).get(k).setActive(true);
								 vertexTraversed.add( outputGraph.get(vert.getNumIndex()).get(k));
							 } 
						 }
					 }
				 }
			 } //end of condition of X axis
			 else{
				 if(vert.getDirection() == vert.movingDownside){
					 if(vert.isText == true)
						 printTextDtoU(vert);	 
					 else
						 printTrackDtoU(vert);
						
						 if(vert.isActive() == false){
							 int j = vert.getTargetVertex().size();
							 Vertex tempVertex;
							 for(int k = 0; k < j; k++){
								 tempVertex = outputGraph.get(vert.getNumIndex()).get(k);
								 Boolean hasThisVertex = false;
								 for(int m = 0 ; m < vertexTraversed.size(); m++){
									 if(tempVertex.getNumIndex() == vertexTraversed.get(m).getNumIndex())
										 hasThisVertex = true;
								 }
								 if(hasThisVertex == false){
									 outputGraph.get(vert.getNumIndex()).get(k).setActive(true);
									 vertexTraversed.add( outputGraph.get(vert.getNumIndex()).get(k));
								 } 
							 }
						 }
					 
				 }
				 else{
					 
					 printTrackUtoD(vert);
					 if(vert.isActive() == false){
						 int j = vert.getTargetVertex().size();
						 Vertex tempVertex;
						 for(int k = 0; k < j; k++){
							 tempVertex = outputGraph.get(vert.getNumIndex()).get(k);
							 Boolean hasThisVertex = false;
							 for(int m = 0 ; m < vertexTraversed.size(); m++){
								 if(tempVertex.getNumIndex() == vertexTraversed.get(m).getNumIndex())
									 hasThisVertex = true;
							 }
							 if(hasThisVertex == false){
								 outputGraph.get(vert.getNumIndex()).get(k).setActive(true);
								 vertexTraversed.add( outputGraph.get(vert.getNumIndex()).get(k));
							 } 
						 }
					 }
				 }
			 }
		 }
	 }

	@Override
	public void mouseClicked(MouseEvent e) {
		
	 	PointerInfo a = MouseInfo.getPointerInfo();
	 	//limpar a imagem do painel e iniciar o detalhe da unidade funcional.

	 	
 	   if(e.getPoint().getX() > 425 && e.getPoint().getX() < 520 && e.getPoint().getY() > 300 && e.getPoint().getY() < 425){
	 		buildMainDisplayArea("register.png");
	 		FunctionUnitVisualization fu = new FunctionUnitVisualization(instructionBinary, register);
	 		fu.run();
 	   }
 	   
 	   if(e.getPoint().getX() > 355 && e.getPoint().getX() < 415 && e.getPoint().getY() > 180 && e.getPoint().getY() < 280){
 		  buildMainDisplayArea("control.png");
	 		FunctionUnitVisualization fu = new FunctionUnitVisualization(instructionBinary, control);
	 		fu.run();
 	   }
 	   
 	   if(e.getPoint().getX() > 560 && e.getPoint().getX() < 620 && e.getPoint().getY() > 450 && e.getPoint().getY() < 520){
	 		buildMainDisplayArea("ALUcontrol.png");
	 		FunctionUnitVisualization fu = new FunctionUnitVisualization(instructionBinary, aluControl);
	 		fu.run();
	 	}
	 	
	}

	@Override
	public void mouseEntered(MouseEvent e) {
	}

	@Override
	public void mouseExited(MouseEvent e) {
	}

	@Override
	public void mouseReleased(MouseEvent e) {
	}
   }
}
