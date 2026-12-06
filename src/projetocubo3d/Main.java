/*
 * Main.java
 *
 * Created on 17 de Novembro de 2007, 23:07
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package projetocubo3d;

/**
 *
 * @author Luiz Eduardo da Silva
 */
import epsgraphics.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.*;
import javax.swing.*;
import javax.swing.event.*;
import java.text.*;
import java.net.*;
import java.io.*;
import javax.imageio.*;


/** Representacao de um modelo Tridimensional */
class Model3D {
    float vert[] = {
     /*	
              ^ y
              |
              +------+
            / |p3  / |p2
          /   |  /   |
         +p7----+p6  |
         |    +-|----+--> x
         |  /  p0   / p1
         |/     | /
         +------+
       /  p4     p5
     z
    
        x, y, z 
       ---------  */
    	0, 0, 0,  /* p0 */
    	1, 0, 0,  /* p1 */
    	1, 1, 0,  /* p2 */
    	0, 1, 0,  /* p3 */
    	0, 0, 1,  /* p4 */
    	1, 0, 1,  /* p5 */
    	1, 1, 1,  /* p6 */
    	0, 1, 1	  /* p7 */
    	
    	/* eixos x, y e z */
    	,
    	1.2F, 0, 0,  /* p8 */
    	0, 1.2F, 0,  /* p9 */
    	0, 0, 1.2F   /* p10 */
    };
    
    float p1[],
          p2[];
    
    int vp1[],
        vp2[];
    
    int nvert = 11;
 
    int con[] = {
    	/* eixos*/ 
    	0, 8,
    	0, 9,
    	0, 10,
    	/*------*/
    	0, 1,
    	0, 3,
    	0, 4,
    	1, 2,
    	1, 5,
    	2, 3,
    	2, 6,
    	4, 5,
    	4, 7,
    	5, 6,
    	6, 7,
    	3, 7,
    	4, 6,
    	1, 6,
    	4, 3,
    	1, 3,
    	2, 7,
    	1, 4
    };

    int ncon = 15;
    
    float pto[] = new float[3];
    float vpto[];
    int tpto[];
    int npto = 7;
    
    int lig[] = {
    	1, 2,
    	2, 3,
    	3, 4,
    	4, 5,
    	5, 6,
    	1, 6,
    	0, 2,
    	0, 4,
    	0, 6
    };

    int nlig = 9;    
    
    int maxvert;
    int maxcon;
    
    int tvert[];
    boolean transformed,
            rachura = true,
            eixo = true,
            notaveis = true,
            rotulos = true;
    Matrix3D mat;
    
    float not[] = new float[36];
    int nnot = 12;
    int tnot[];
    int lignot[] = {
        0, 1,
        1, 2,
        2, 3,
        3, 0,
        0, 2,
        1, 3,
        4, 6,
        5, 7
    };
    int nlignot = 8;

    float xmin, xmax, ymin, ymax, zmin, zmax;
    int MaxXTela, MaxYTela, MinXTela, MinYTela;

    Model3D () {
	  mat = new Matrix3D ();
	  //mat.xrot(20);
	  //mat.yrot(30);
    }
    
    void setaX (int X)
    {
    	pto[0] = X;
    }
    
    /** Transforma todos os pontos neste modelo */
    void transform() {
        if (transformed || nvert <= 0)
            return;
        if (tvert == null || tvert.length < nvert * 3)
        {
            tvert = new int[nvert*3];
            vpto = new float[21];
            tpto = new int[21];
            p1 = new float[57];
            p2 = new float[57];
            vp1 = new int[57];
            vp2 = new int[57]; 
            tnot = new int[36];
        }
/*	
              ^ y
              |
              a------b
            / |    / |
          /   |  /   |
         f------p    |
         |    0-|----c--> x
         |  /   |   / 
         |/     | /
         e------d
       /       
     z
*/		
        /* coordenadas das linhas ligadas ao ponto */
	vpto[0] = pto[0];  vpto[1] = pto[1];  vpto[2] = pto[2];  /* ponto p */
	vpto[3] = 0;       vpto[4] = pto[1];  vpto[5] = 0;       /* ponto a */
        vpto[6] = pto[0];  vpto[7] = pto[1];  vpto[8] = 0;       /* ponto b */
        vpto[9] = pto[0];  vpto[10] = 0;      vpto[11] = 0;      /* ponto c */
        vpto[12] = pto[0]; vpto[13] = 0;      vpto[14] = pto[2]; /* ponto d */
        vpto[15] = 0;      vpto[16] = 0;      vpto[17] = pto[2]; /* ponto e */
        vpto[18] = 0;      vpto[19] = pto[1]; vpto[20] = pto[2]; /* ponto f */
        
        /* coordenadas das linhas de rachuras */
        float k = 0.1F;
        for (int i = 0; i < 27; i+=3)
        {
            p1[i] = 0; p1[i+1] = 0; p1[i+2] = k;
            p2[i] = k; p2[i+1] = 0; p2[i+2] = 0;
            k += 0.1F;
        }
        p1[27] = 0;  p1[28] = 0;  p1[29] = 1;
        p2[27] = 1;  p2[28] = 0;  p2[29] = 0;
        k = 0.1F;
        for (int i = 30; i < 57; i+=3)
        {
            p1[i] = k; p1[i+1] = 0; p1[i+2] = 1;
            p2[i] = 1; p2[i+1] = 0; p2[i+2] = k;
            k += 0.1F;
        }
        
        /* coordenadas das linhas dos pontos notaveis */
        /* |u2              o qDy
         * |             /     \      .T
         * |  .Dy  B  /           o A
         * |       o           /    \  
         * |    /      \    /          o qDx
         * | /           /           /
         * o qNDx     /     \     /
         * |  \    /           o D
         * |    o C         /       .Dx
         * | .I   \      /
         * +--------o--------------------u1
                     qNDy                */        
        
        float e = pto[1]; 
      /* Relacionado a projecao temos:  
       * eixo Y            eixo Z      eixo X 
       * ---------------------------------------------------------*/ 
      /* Pontos nao extremos */
        not[0]=1;          not[1]=e;   not[2]=1-e;        /* qDy  */
        not[3]=1-e;        not[4]=e;   not[5]=1;          /* qDx  */
        not[6]=0;          not[7]=e;   not[8]=e;          /* qNDy */
        not[9]=e;          not[10]=e;  not[11]=0;         /* qNDx */
        not[12]=(2-e)/2;   not[13]=e;  not[14]=(2-e)/2;   /* ponto A */
        not[15]=e+(1-e)/2; not[16]=e;  not[17]=(1-e)/2;   /* ponto B */
        not[18]=e/2;       not[19]=e;  not[20]=e/2;       /* ponto C */
        not[21]=(1-e)/2;   not[22]=e;  not[23]=e+(1-e)/2; /* ponto D */
        
      /* Pontos extremos */
        not[24]=(4-e)/4;   not[25]=e;  not[26]=(4-e)/4;   /* T   */
        not[27]=(1-e)/4;   not[28]=e;  not[29]=(3+e)/4;   /* Dx  */
        not[30]=e/4;       not[31]=e;  not[32]=e/4;       /* _|_ */
        not[33]=(3+e)/4;   not[34]=e;  not[35]=(1-e)/4;   /* Dy  */
        
	mat.transform(vert, tvert, nvert);
	mat.transform(vpto, tpto, npto);
        mat.transform(p1, vp1, 19);
        mat.transform(p2, vp2, 19);
        mat.transform(not, tnot, nnot);
	transformed = true;
    }


    String diagnostico (float m1, float m2, float e1)
    {
      float c1, c2, c3, c4, gc, gi, e; 
      if (m2 > m1) 
        e = m2 - m1;
      else 
        e = m1 - m2;
      
      gc = m1-m2;
      gi = (m1+m2)-1;  
      
      c1 = e1;     /* valor superior de controle de certeza */
      c2 = -e1;    /* valor inferior de controle de certeza */
      c3 = 1-e1;   /* valor superior de controle de incerteza */
      c4 = e1-1;   /* valor inferior de controle de incerteza */

      if (gc >= c1) 
          return ("V");  /* Dx */
      if (Math.abs(gc) >= Math.abs(c2)) 
          return ("F");  /* Dy */
      if (gi >= c3)
          return ("\u252C"); /* T */
      if (Math.abs(gi) >= Math.abs(c4))
          return ("\u2534");  /* I */
      if (gc == 0 && gi == 0) 
          return ("Indeterminacao");
      /* Quadrante 1 */
      /* ----------- */
      if (gc >= 0 && gc < c1 && gi >= 0 && gi < c3) {
          if (gi < c3/c1*gc)
            return ("V" + "\u2192" + "qV"); /* Dx->qDx */
         return ("\u252C" + "\u2192" + "qV"); /* T->qDx */
      }
      /* Quadrante 2 */
      /* ----------- */
      if (gc  > c2 && gc <= 0 && gi >= 0 && gi < c3) {
         if (Math.abs(gi) < Math.abs(c3/c2*gc))
            return ("F" + "\u2192" + "qF"); /* Dy->qDy */
         return ("\u252C" + "\u2192" + "qF"); /* T->qDy */
      }
      /* Quadrante 3 */
      /* ----------- */
      if (gc > c2 && gc < 0 && gi > c4 && gi <= 0) {
         if (Math.abs(gi) < Math.abs(c4/c2*gc))
            return ("F" + "\u2192" + "q~V");  /* Dy->qNDx */
         return ("\u2534" + "\u2192" + "q~V");  /* I->qNDx */
      }      
      /* Quadrante 4 */
      /* ----------- */
      if (gc >= 0 && gc < c1 && gi > c4 && gi <= 0) {
         if (gi >= c4/c1*gc)
            return ("V" + "\u2192" + "q~F"); /* Dx->qNDy */
         return ("\u2534" + "\u2192" + "q~F");  /* I->qNDy */
      }

      return "";
   }    
    
    /** 
     * Desenha o modelo tridimensional usando um contexto grafico.
     * Usa a matriz deste modelo para mapear o espaco do modelo para o
     * espaco da tela.
     */
    
    void paint(Graphics g) {
	if (vert == null || nvert <= 0)
           return;
	transform();
	int lim = ncon;
	int c[] = con;
	int v[] = tvert;
	if (lim <= 0 || nvert <= 0)
           return;
	        
	/* Desenha o cubo */
	g.setColor(Color.GRAY);
	for (int i = 3; i < lim; i++) {
	    int pt1 = 3 * c[2*i];
	    int pt2 = 3 * c[2*i+1];
            g.drawLine(v[pt1], v[pt1 + 1], v[pt2], v[pt2 + 1]);
	}
                
        /* Desenha o rachurado */
        if (rachura)
        {
            g.setColor(Color.GRAY);
            for (int i = 0; i < 19; i++)
                g.drawLine(vp1[3*i], vp1[3*i+1], vp2[3*i], vp2[3*i+1]);
        }

        /* Desenha os eixos */
	g.setColor(Color.BLACK);
	for (int i = 0; i < 3; i++) {
	     int pt1 = 3 * c[2*i];
	     int pt2 = 3 * c[2*i+1];
             g.drawLine(v[pt1], v[pt1 + 1], v[pt2], v[pt2 + 1]);
	}

        if (notaveis)
        {
          g.setColor(Color.RED);
          for (int i = 0; i < nlignot; i++) {
              int pt1 = 3 * lignot[2*i];
              int pt2 = 3 * lignot[2*i+1];
              g.drawLine(tnot[pt1], tnot[pt1 + 1], tnot[pt2], tnot[pt2 + 1]);
          }
        }                
                
        /* Desenha o cubo relacionado ao ponto */
        if (eixo)
        {
            g.setColor(Color.BLUE);
            for (int i = 0; i < nlig; i++) {
                int pt1 = 3 * lig[2*i];
                int pt2 = 3 * lig[2*i+1];
                g.drawLine(tpto[pt1], tpto[pt1 + 1], tpto[pt2], tpto[pt2 + 1]);
            }
        }
        
        g.setColor(Color.BLUE);
        /* Desenha o Ponto no Cubo */
	g.fillOval (tpto[0]-2, tpto[1]-2, 5, 5);
        
        /* Desenha os rotulos */
        g.setColor(Color.BLUE);
	g.drawString ("p", tpto[0]+2, tpto[1]-2);
	g.drawString ("\u03BB", v[3*8], v[3*8+1]); /*  "u"+"2"*/

        DecimalFormat f = new DecimalFormat();
        DecimalFormatSymbols d = new DecimalFormatSymbols();
        d.setDecimalSeparator('.');
        f.setDecimalFormatSymbols(d);             
	g.drawString ("\u03B5"+"=" + f.format(pto[1]), v[3*9]+3, v[3*9+1]+12); /* e */
        g.drawString ("[Diag="+ 
                diagnostico (pto[2],pto[0],pto[1])+"]", v[3*9]+3, v[3*9+1]+22);
                
        //g.drawString ("e", v[3*9], v[3*9+1]);
	g.drawString ("\u03BC", v[3*10], v[3*10+1]); /* "u"+"1" */
        if (rotulos)
        {
           g.drawString("qF", tnot[0], tnot[1]);    /* qDy */
           g.drawString("qV", tnot[3], tnot[4]);    /* qDx */
           g.drawString("q~F", tnot[6], tnot[7]);   /* qNDy */
           g.drawString("q~V", tnot[9], tnot[10]);  /* qNDx */
           g.drawString("\u252C", tnot[24], tnot[25]);    /* T */
           g.drawString("V", tnot[27], tnot[28]);   /* Dx */
           g.drawString("\u2534", tnot[30], tnot[31]);    /* I */
           g.drawString("F", tnot[33], tnot[34]);   /* Dy */
        }
    }

    void calculaLimites() {        
        int c[] = con;
        int lim = ncon;
        int v[] = tvert;
        MaxXTela = Integer.MIN_VALUE;
        MaxYTela = Integer.MIN_VALUE;
        MinXTela = Integer.MAX_VALUE;
        MinYTela = Integer.MAX_VALUE;
        for (int i = 0; i < lim; i++) {
            int pt1 = 3 * c[2 * i];
            int pt2 = 3 * c[2 * i + 1];
            if (v[pt1] > MaxXTela) MaxXTela = v[pt1];
            if (v[pt1+1] > MaxYTela) MaxYTela = v[pt1+1];
            if (v[pt2] > MaxXTela) MaxXTela = v[pt2];
            if (v[pt2+1] > MaxYTela) MaxYTela = v[pt2+1];

            if (v[pt1] < MinXTela) MinXTela = v[pt1];
            if (v[pt1+1] < MinYTela) MinYTela = v[pt1+1];
            if (v[pt2] < MinXTela) MinXTela = v[pt2];
            if (v[pt2+1] < MinYTela) MinYTela = v[pt2+1];
        }
        MinXTela -= 10;
        MinYTela -= 10;
        MaxXTela += 10;
        MaxYTela += 10;
    }

    void salvaEps ()
    {
        int lim = ncon;
        int c[] = con;
        int v[] = tvert;
        if (lim <= 0 || nvert <= 0) {
            return;
        }

        calculaLimites();

        /* Desenha o cubo */
        try {
            FileOutputStream finalImage = new FileOutputStream("cubo.eps");
            EpsGraphics2D g = new EpsGraphics2D("Cubo - LPA3v (byDu)", finalImage, 0, 0, MaxXTela-MinXTela+20, MaxYTela-MinYTela+20);
            g.setFont(new java.awt.Font("Courier New", 0, 12));

            g.setColor(Color.GRAY);
            for (int i = 3; i < lim; i++) {
                int pt1 = 3 * c[2 * i];
                int pt2 = 3 * c[2 * i + 1];
                g.drawLine(v[pt1]-MinXTela, v[pt1 + 1]-MinYTela, v[pt2]-MinXTela, v[pt2 + 1]-MinYTela);
            }

            /* Desenha o rachurado */
            if (rachura) {
                g.setColor(Color.GRAY);
                for (int i = 0; i < 19; i++) {
                    g.drawLine(vp1[3 * i]-MinXTela, vp1[3 * i + 1]-MinYTela, vp2[3 * i]-MinXTela, vp2[3 * i + 1]-MinYTela);
                }
            }

            /* Desenha os eixos */
            g.setColor(Color.BLACK);
            for (int i = 0; i < 3; i++) {
                int pt1 = 3 * c[2 * i];
                int pt2 = 3 * c[2 * i + 1];
                g.drawLine(v[pt1]-MinXTela, v[pt1 + 1]-MinYTela, v[pt2]-MinXTela, v[pt2 + 1]-MinYTela);
            }

            if (notaveis) {
                g.setColor(Color.RED);
                for (int i = 0; i < nlignot; i++) {
                    int pt1 = 3 * lignot[2 * i];
                    int pt2 = 3 * lignot[2 * i + 1];
                    g.drawLine(tnot[pt1]-MinXTela, tnot[pt1 + 1]-MinYTela, tnot[pt2]-MinXTela, tnot[pt2 + 1]-MinYTela);
                }
            }

            /* Desenha o cubo relacionado ao ponto */
            if (eixo) {
                g.setColor(Color.BLUE);
                for (int i = 0; i < nlig; i++) {
                    int pt1 = 3 * lig[2 * i];
                    int pt2 = 3 * lig[2 * i + 1];
                    g.drawLine(tpto[pt1]-MinXTela, tpto[pt1 + 1]-MinYTela, tpto[pt2]-MinXTela, tpto[pt2 + 1]-MinYTela);
                }
            }

            g.setColor(Color.BLUE);
            /* Desenha o Ponto no Cubo */
            g.fillOval(tpto[0] -MinXTela - 2, tpto[1] - MinYTela - 2, 5, 5);

            /* Desenha os rotulos */
            g.setColor(Color.BLUE);
            g.drawString("p", tpto[0] + 2 - MinXTela, tpto[1] - 2 - MinYTela);
            g.drawString("\u03BB", v[3 * 8] - MinXTela, v[3 * 8 + 1] - MinYTela); /*  "u"+"2"*/

            DecimalFormat f = new DecimalFormat();
            DecimalFormatSymbols d = new DecimalFormatSymbols();
            d.setDecimalSeparator('.');
            f.setDecimalFormatSymbols(d);
            g.drawString("\u03B5" + "=" + f.format(pto[1]), v[3 * 9] + 3 - MinXTela, v[3 * 9 + 1] + 12 - MinYTela); /* e */
            g.drawString("[Diag="
                    + diagnostico(pto[2], pto[0], pto[1]) + "]", v[3 * 9] + 3 - MinXTela, v[3 * 9 + 1] + 22 - MinYTela);

            //g.drawString ("e", v[3*9], v[3*9+1]);
            g.drawString("\u03BC", v[3 * 10] - MinXTela, v[3 * 10 + 1] - MinYTela); /* "u"+"1" */
            if (rotulos) {
                g.drawString("qF", tnot[0] - MinXTela, tnot[1] - MinYTela);    /* qDy */
                g.drawString("qV", tnot[3] - MinXTela, tnot[4] - MinYTela);    /* qDx */
                g.drawString("q~F", tnot[6] - MinXTela, tnot[7] - MinYTela);   /* qNDy */
                g.drawString("q~V", tnot[9] - MinXTela, tnot[10] - MinYTela);  /* qNDx */
                g.drawString("\u252C", tnot[24] - MinXTela, tnot[25] - MinYTela);    /* T */
                g.drawString("V", tnot[27] - MinXTela, tnot[28] - MinYTela);   /* Dx */
                g.drawString("\u2534", tnot[30] - MinXTela, tnot[31] - MinYTela);    /* I */
                g.drawString("F", tnot[33] - MinXTela, tnot[34] - MinYTela);   /* Dy */
            }
            g.flush();
            g.close();
            finalImage.close();
        } catch (IOException e) {};
    }

    /** Encontra os limites do modelo */
    void findBB() {
	if (nvert <= 0)
            return;
	float v[] = vert;
	float xmi = v[0], xmax = xmi;
	float ymi = v[1], ymax = ymi;
	float zmi = v[2], zmax = zmi;
	for (int i = nvert * 3; (i -= 3) > 0;) {
            float x = v[i];
            if (x < xmi) xmi = x;
            if (x > xmax) xmax = x;
	    float y = v[i + 1];
            if (y < ymi) ymi = y;
	    if (y > ymax) ymax = y;
	    float z = v[i + 2];
	    if (z < zmi) zmi = z;
	    if (z > zmax) zmax = z;
	}
	this.xmax = xmax;
	this.xmin = xmi;
	this.ymax = ymax;
	this.ymin = ymi;
	this.zmax = zmax;
	this.zmin = zmi;
    }
}

public class Main implements Runnable
{
    AnimationPanel animationPanel;
    Thread animator;
    boolean animate, roda, varia_e;
 
    public Main (AnimationPanel ap)
    {
        animationPanel = ap;
        animate = false;
        roda = false;    
        varia_e = true;
    }
 
    public void run()
    {
        while(animate)
        {
            try
            {
                Thread.sleep(40);
            }
            catch(InterruptedException ie)
            {
                System.err.println("interrupt: " + ie.getMessage());
                animate = false;
            }
            if (roda)
                animationPanel.moveCubo();
            if (varia_e)
                animationPanel.moveEstados();
         }
    }
 
    private void start()
    {
        if(!animate)
        {
            animate = true;
            animator = new Thread(this);
            animator.setPriority(Thread.NORM_PRIORITY);
            animator.start();
        }
    }
 
    private void stop()
    {
        animate = false;
        animator = null;
    }
 
    public static void main(String[] args)
    {
        AnimationPanel animationPanel = new AnimationPanel();
        Main test = new Main(animationPanel);
        JFrame f = new JFrame();
        
      
        JWindow window = new JWindow (f);
        URL imageURL = projetocubo3d.Main.class.getResource("Abertura.jpg");
        Image image = Toolkit.getDefaultToolkit().getImage (imageURL);
        //Image image = Toolkit.getDefaultToolkit().getImage ("Abertura.jpg");
        
        ImageCanvas canvas = new ImageCanvas (image);

        window.add (canvas, "Center");

        Dimension scrnSize = Toolkit.getDefaultToolkit().getScreenSize();
        int imgWidth = image.getWidth (f),
            imgHeight = image.getHeight (f);

        window.setLocation (scrnSize.width/2 - (imgWidth/2),
                            scrnSize.height/2 - (imgHeight/2));

        window.setSize (imgWidth,imgHeight);
        window.setVisible(true);
        window.toFront();

        try { Thread.sleep(3000); }
        catch (Exception e) { e.printStackTrace(); }
        window.dispose ();
        
        
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.getContentPane().add(test.getNorthPanel(), "North");
        f.getContentPane().add(animationPanel);
        f.getContentPane().add(test.getSouthPanel(), "South");
        f.setTitle("Cubo Unitario - LPA3v");
        f.setSize(800,600);
        f.setLocation(scrnSize.width/2-400, scrnSize.height/2-300);
        f.setVisible(true);
    }
 
    private JPanel getNorthPanel()
    {
        final JTextField 
              posX = new JTextField("0.5", 4), /* u2 */
              posY = new JTextField ("0.3", 4), /* e */
              posZ = new JTextField ("0.8", 4), /* u1 */
              delta = new JTextField ("2.0", 4);
 	   
        final JLabel lbPosX = new JLabel("\u03BB"),   
                lbPosY = new JLabel("\u03B5"),  
                lbPosZ = new JLabel("\u03BC"),  
                lbDelta = new JLabel("\u03B4");

        // posY.setEditable(false);

        posX.addActionListener(new ActionListener(){
           public void actionPerformed(ActionEvent ae) 
           {
             float px, py, pz;
             DecimalFormat f = new DecimalFormat();
             DecimalFormatSymbols d = new DecimalFormatSymbols();
             d.setDecimalSeparator('.');
             f.setDecimalFormatSymbols(d);             
             px = Float.parseFloat(posX.getText());
             pz = Float.parseFloat(posZ.getText());
             if (px > pz)
                 posY.setText(f.format(px-pz));
             else
                 posY.setText(f.format(pz-px));
             animationPanel.setaPosX (px);
           }
        });

       	posY.addActionListener(new ActionListener(){
           public void actionPerformed(ActionEvent ae) 
           {
             animationPanel.setaPosY (Float.parseFloat(posY.getText()));
           }
        });
        
	posZ.addActionListener(new ActionListener(){
           public void actionPerformed(ActionEvent ae) 
           {
             float px, pz;
             DecimalFormat f = new DecimalFormat();
             DecimalFormatSymbols d = new DecimalFormatSymbols();
             d.setDecimalSeparator('.');
             f.setDecimalFormatSymbols(d);
             px = Float.parseFloat(posX.getText());
             pz = Float.parseFloat(posZ.getText());
             if (px > pz)
                 posY.setText(f.format(px-pz));
             else
                 posY.setText(f.format(pz-px));
             animationPanel.setaPosZ (pz);
           }
        });

       	delta.addActionListener(new ActionListener(){
           public void actionPerformed(ActionEvent ae) 
           {
             animationPanel.setaGama (Float.parseFloat(delta.getText()));
           }
        });
        
        animationPanel.iniciaPos (Float.parseFloat(posX.getText()),
                                  Float.parseFloat(posY.getText()),
                                  Float.parseFloat(posZ.getText()));

        final JCheckBox 
                rachura = new JCheckBox("Rachura"), 
                eixo = new JCheckBox("Eixos"),
                notaveis = new JCheckBox("Pontos"),
                rotulos = new JCheckBox("Rotulos");
        
        rachura.setSelected(true);
        eixo.setSelected(true);
        notaveis.setSelected(true);
        rotulos.setSelected(true);
        
        rachura.addChangeListener( new ChangeListener()
        {
            public void stateChanged(ChangeEvent e)
            {
                if(rachura.isSelected())
                    animationPanel.setaRachura (true);
                else
                    animationPanel.setaRachura (false);
            }
              
        });

        eixo.addChangeListener( new ChangeListener()
        {
            public void stateChanged(ChangeEvent e)
            {
                if(eixo.isSelected())
                    animationPanel.setaEixo (true);
                else
                    animationPanel.setaEixo (false);
            }
              
        });

        notaveis.addChangeListener( new ChangeListener()
        {
            public void stateChanged(ChangeEvent e)
            {
                if(notaveis.isSelected())
                    animationPanel.setaNotaveis (true);
                else
                    animationPanel.setaNotaveis (false);
            }
              
        });

        rotulos.addChangeListener( new ChangeListener()
        {
            public void stateChanged(ChangeEvent e)
            {
                if(rotulos.isSelected())
                    animationPanel.setaRotulos (true);
                else
                    animationPanel.setaRotulos (false);
            }
              
        });
        
        
        JPanel panel = new JPanel();
        //panel.setBorder(BorderFactory.createLoweredBevelBorder());
        panel.setBorder(BorderFactory.createEtchedBorder());
        panel.add(lbPosZ);
        panel.add(posZ);
        panel.add(lbPosX);
        panel.add(posX);
        panel.add(lbPosY);
        panel.add(posY);
        panel.add(lbDelta);
        panel.add(delta);
        panel.add(rachura);
        panel.add(eixo);
        panel.add(notaveis);
        panel.add(rotulos);
        return panel;
    }
 
    private JPanel getSouthPanel()
    {
        final JButton
            start = new JButton("Anima"),
            stop  = new JButton("Finaliza"),
            pos0  = new JButton("Pos_0"),
            posX  = new JButton("Projecao"),
            salvaPng = new JButton("Salva Png"),
            salvaEps = new JButton("Salva Eps");
        final JCheckBox 
            rotacao = new JCheckBox("Roda"),
            variaE = new JCheckBox ("Varia_E");
        
        rotacao.setSelected(false);
        variaE.setSelected(true);
        rotacao.addChangeListener( new ChangeListener()
        {
            public void stateChanged(ChangeEvent e)
            {
                if(rotacao.isSelected())
                    roda = true;
                else
                    roda = false;
            }
              
        });
        variaE.addChangeListener( new ChangeListener()
        {
            public void stateChanged(ChangeEvent e)
            {
                if(variaE.isSelected())
                    varia_e = true;
                else
                    varia_e = false;
            }
              
        });        
        ActionListener l = new ActionListener()
        {
            public void actionPerformed(ActionEvent e)
            {
                JButton button = (JButton)e.getSource();
                if(button == start)
                    start();
                if(button == stop)
                    stop();
                if(button == pos0)
                    animationPanel.posInicial();
                if(button == posX)
                    animationPanel.projecao();
                if(button == salvaPng)
                    animationPanel.salvaImagem();
                if(button == salvaEps)
                    animationPanel.salvaEps();
            }
        };
        start.addActionListener(l);
        stop.addActionListener(l);
        pos0.addActionListener(l);
        posX.addActionListener(l);
        salvaPng.addActionListener(l);
        salvaEps.addActionListener(l);
        JPanel panel = new JPanel();
        //panel.setBorder(BorderFactory.createLoweredBevelBorder());
        panel.setBorder(BorderFactory.createEtchedBorder());
        panel.add(rotacao);
        panel.add(variaE);
        panel.add(start);
        panel.add(stop);
        panel.add(pos0);
        panel.add(posX);
        panel.add(salvaPng);
        panel.add(salvaEps);
        return panel;
    }
}
 
class AnimationPanel extends JPanel
   implements MouseListener, MouseMotionListener
 {
    private static final long serialVersionUID = 1L;

    public AnimationPanel()
    {
       setSize (600,500);
       amat.yrot(-30);
       amat.xrot(-30);
       amat.zrot(0);
       vgama = 2;
       Model3D m = new Model3D ();
       md = m;
       calculaXfac();
       addMouseListener(this);
       addMouseMotionListener(this);
       setVisible (true);
       //this.setFont(new java.awt.Font("Courier New", 0, 10));
    }
    
    private void calculaXfac ()
    {
       md.findBB();
       float xw = md.xmax - md.xmin;
       float yw = md.ymax - md.ymin;
       float zw = md.zmax - md.zmin;
       if (yw > xw)
       xw = yw;
       if (zw > xw)
       xw = zw;
       float f1 = getSize().width / xw;
       float f2 = getSize().height / xw;
       xfac = (f1 < f2 ? f1 : f2) * escala;        
    }
    
    public void posInicial ()
    {
       amat.unit();
       amat.yrot(-30);
       amat.xrot(-30);
       amat.zrot(0);
       repaint();
    }
    
    public void projecao ()
    {
        amat.unit();
        amat.xrot(-90);
        amat.yrot(0);
        amat.zrot(90);
        repaint();
    }
    
    public void iniciaPos (float px, float py, float pz)
    {
        md.pto[0] = px;
        md.pto[1] = py;
        md.pto[2] = pz;
        repaint();
    }
    
    public void setaPosX (float px)
    {
        md.pto[0] = px;
        if (md.pto[2] > md.pto[0])
            md.pto[1] = md.pto[2]-md.pto[0];
        else
            md.pto[1] = md.pto[0]-md.pto[2];
        repaint();
    }

    public void setaPosY (float py)
    {
        md.pto[1] = py;
        repaint();
    }

    public void setaPosZ (float pz)
    {
        md.pto[2] = pz;
        if (md.pto[2] > md.pto[0])
            md.pto[1] = md.pto[2]-md.pto[0];
        else
            md.pto[1] = md.pto[0]-md.pto[2];
        repaint();
    }
    
    public void setaGama (float gama)
    {
        valorX = md.pto[1];
        vgama = gama;
    }
    
    public void moveCubo ()
    {
        amat.yrot(2);
        repaint();
    }
    
    public void moveEstados ()
    {
       valorX += IncE;
       md.pto[1] = (float)-Math.pow(valorX,vgama) + 1;
       if (valorX >= 1)
       {
          IncE = -0.01F;
          valorX += IncE;
          md.pto[1] = (float)-Math.pow(valorX,vgama) + 1;
       }
       if (valorX <= 0)
       {
          IncE = 0.01F;
          valorX += IncE;
          md.pto[1] = (float)-Math.pow(valorX,vgama) + 1;
       }       
       repaint();
    }
    public void setaRachura (boolean b)
    {
        md.rachura = b;
        repaint();
    }
    
    public void setaEixo (boolean b)
    {
        md.eixo = b;
        repaint();
    }
    
    public void setaNotaveis (boolean b)
    {
        md.notaveis = b;
        repaint();
    }
    
    public void setaRotulos (boolean b)
    {
        md.rotulos = b;
        repaint();
    }
    
    public  void mouseClicked(MouseEvent e) {
    }

    public  void mousePressed(MouseEvent e) {
        prevx = e.getX();
        prevy = e.getY();
        e.consume();
    }

    public  void mouseReleased(MouseEvent e) {
    }

    public  void mouseEntered(MouseEvent e) {
    }

    public  void mouseExited(MouseEvent e) {
    }

    public  void mouseDragged(MouseEvent e) {
        int x = e.getX();
        int y = e.getY();

        tmat.unit();
        float xtheta = (prevy - y) * 360.0f / getSize().width;
        float ytheta = (x - prevx) * 360.0f / getSize().height;
        tmat.xrot(xtheta);
        tmat.yrot(ytheta);
        amat.mult(tmat);
        if (painted) {
            painted = false;
            repaint();
        }
        prevx = x;
        prevy = y;
        e.consume();
    }

    public  void mouseMoved(MouseEvent e) {
    }

    @Override
    public void paint(Graphics g) {
        if (md != null) {
            int w = this.getSize().width;
            int h = this.getSize().height;
            g.setColor (Color.white);
            g.fillRect (0,0,w,h);
            md.mat.unit();
            md.mat.mult(amat);
            calculaXfac();
            md.mat.scale(xfac, -xfac, 8 * xfac / w);
            md.mat.translate(w / 2, h / 2, 8);
            md.transformed = false;
            md.paint(g);
            setPainted();
        }
    }
    
    public void salvaImagem ()
    {
        try {
          BufferedImage image = new BufferedImage(
                this.getBounds().width,
                this.getBounds().height,
                BufferedImage.TYPE_INT_RGB
                );
          Graphics gfx = image.createGraphics();
          this.paint(gfx);
          image.flush();

		  ImageIO.write(image, "png", new File("salva.png"));
          JOptionPane.showMessageDialog(this,"Imagem (" +
                  image.getWidth() + " x " + image.getHeight() +
                  " pixels) gravada no arquivo \"Salva.png\".",
                  "Resultado da Gravacao",
                  JOptionPane.INFORMATION_MESSAGE);		  
        }
        catch (Exception e) {
           JOptionPane.showMessageDialog(this,
	         "Nao foi possivel SALVAR o arquivo", 
                 "Erro de Salvamento",
		     JOptionPane.ERROR_MESSAGE);
        };
    }

    void salvaEps() {
        md.salvaEps();
    }

    private synchronized void setPainted() {
	painted = true;
	notifyAll();
    }
 
    private static float IncE = -0.01F;
    private static float valorX = 1.0F;
    public static Model3D md;
    private boolean painted = true;
    private float xfac;
    private int prevx, prevy;
    private float vgama;
    private float xtheta = 0.0F, ytheta = 0.0F;
    private float escala = 0.45F;
    private transient Matrix3D amat = new Matrix3D(), 
                     tmat = new Matrix3D();    
}

class ImageCanvas extends java.awt.Canvas {
  private static final long serialVersionUID = 1L;
  private transient Image image;
  
  public ImageCanvas (Image image) {
    MediaTracker mt = new MediaTracker (this);
    mt.addImage (image, 0);

    try {mt.waitForID (0);}
    catch (Exception e) { e.printStackTrace(); }
    this.image = image;
  }
  
    @Override
  public void paint (Graphics g) {
    g.drawImage (image, 0, 0, this);
  }

    @Override
  public void update (Graphics g) {
    paint (g);
  }
}

