import javax.swing.*;
import java.awt.*;

public class StockPion extends JPanel {
    private Case[][] monStockPion;
    private CouleurPion couleur;

    public StockPion(CouleurPion couleur) {
    	setLayout (new GridLayout (6,2));
    	monStockPion = new Case[6][2];
    	for (int i = 0; i < 6; i++) {
    		for (int j = 0; j < 2; j++) {
				Case a = new Case (Color.yellow,j,i,0);
				Pion p = new Pion (couleur);
				a.setPion(p);
				monStockPion [i][j] = a;
				add(a);
			}
    	}
    }
}
