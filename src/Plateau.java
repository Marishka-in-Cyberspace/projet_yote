import java.awt.*;
import javax.swing.*;

public class Plateau extends JPanel {
 
    private Case[][] monPlateau;

    // Case "sautee" lors de la derniere prise (null si le dernier coup etait un simple deplacement) : sert a annuler
    private Case dernierePriseMilieu = null;

    public Plateau() {
	 setLayout (new GridLayout (6,5));
	 monPlateau = new Case[6][5];
	 for(int i = 0; i < 6; i++) {
		 for( int j = 0; j < 5; j++) {
			 Case a = new Case (Color.pink,j,i,0);
			 monPlateau [i][j] = a;
			 add(a);
			 
		 }
	 }
    }

    public boolean isIn(Case c){
    	for (int i = 0; i < 6; i++) {
    		for(int j = 0; j < 5; j++){
    			if (monPlateau [i][j] == c) {
    				return true;
    			}
    			
    		}
 
    	}
    	return false;
    	}

    public int coupValide(Case dep, Case arr) {
    	//Teste si la Pion qui est en dep peut de deplacer en arr : renvoie 0 si deplacement interdit, 1 si deplacement valide, 2 si prise valide
     if (verifieDeplacementHor(dep,arr) || verifieDeplacementVert(dep,arr)) {
    	 return 1;
     } 
     if (verifieDeplacementHorPrise(dep,arr) || verifieDeplacementVertPrise(dep,arr)) {
    	 return 2;
     }
     return 0;
    }

    public boolean verifieDeplacementVertPrise(Case dep, Case arr) {
        if (dep == null || arr == null || !isIn(dep) || !isIn(arr)) {
            return false;
        }
        if (!dep.isOccupe() || arr.isOccupe()) {
            return false;
        }
        // meme colonne et saut de 2 cases
        if (dep.getAbscisse() != arr.getAbscisse()
                || Yote.abs(dep.getOrdonnee() - arr.getOrdonnee()) != dep.getPion().getMvtPrise()) {
            return false;
        }
        // la case sautee doit contenir un pion adverse
        Case milieu = casePrise(dep, arr);
        return milieu != null && milieu.isOccupe()
                && milieu.getPion().getCouleur() != dep.getPion().getCouleur();
    }

    public boolean verifieDeplacementHorPrise(Case dep, Case arr) {
        if (dep == null || arr == null || !isIn(dep) || !isIn(arr)) {
            return false;
        }
        if (!dep.isOccupe() || arr.isOccupe()) {
            return false;
        }
        // meme ligne et saut de 2 cases
        if (dep.getOrdonnee() != arr.getOrdonnee()
                || Yote.abs(dep.getAbscisse() - arr.getAbscisse()) != dep.getPion().getMvtPrise()) {
            return false;
        }
        // la case sautee doit contenir un pion adverse
        Case milieu = casePrise(dep, arr);
        return milieu != null && milieu.isOccupe()
                && milieu.getPion().getCouleur() != dep.getPion().getCouleur();
    }

    public boolean verifieDeplacementVert(Case dep, Case arr){
    	  if (dep == null || arr == null || !isIn(dep) || !isIn(arr)) {
    	        return false;
    	    }
    	    if (!dep.isOccupe() || arr.isOccupe()) {
    	        return false;
    	    }
    	    return dep.getAbscisse() == arr.getAbscisse()
    	            && Yote.abs(dep.getOrdonnee() - arr.getOrdonnee()) == dep.getPion().getMvt();
    	
    }

    public boolean verifieDeplacementHor(Case dep, Case arr){
    	   if (dep == null || arr == null || !isIn(dep) || !isIn(arr)) {
    	        return false;
    	    }
    	    if (!dep.isOccupe() || arr.isOccupe()) {
    	        return false;
    	    }
    	    return dep.getOrdonnee() == arr.getOrdonnee()
    	            && Yote.abs(dep.getAbscisse() - arr.getAbscisse()) == dep.getPion().getMvt();
    	
    }


    public Case casePrise(Case dep, Case arr){
    		if (dep == null || arr == null || !isIn(dep) || !isIn(arr)) {
    			return null;
    		}
    		// la case sautee est au milieu de dep et arr (saut de 2 cases en ligne ou en colonne)
    		if (dep.getAbscisse() == arr.getAbscisse() && Yote.abs(dep.getOrdonnee() - arr.getOrdonnee()) == 2) {
    			return monPlateau[(dep.getOrdonnee() + arr.getOrdonnee()) / 2][dep.getAbscisse()];
    		}
    		if (dep.getOrdonnee() == arr.getOrdonnee() && Yote.abs(dep.getAbscisse() - arr.getAbscisse()) == 2) {
    			return monPlateau[dep.getOrdonnee()][(dep.getAbscisse() + arr.getAbscisse()) / 2];
    		}
    		return null;
    }


   public void jouerCoupPrise(Case dep, Case arr) {
       Case milieu = casePrise(dep, arr);
       Pion p = dep.getPion();
       CouleurPion adverse = adversaire(p.getCouleur());

       // le pion saute : il quitte dep, arrive en arr, et le pion adverse saute est retire
       arr.setPion(p);
       dep.setPion(null);
       milieu.setPion(null);
       if (adverse == CouleurPion.blanc) {
           Yote.nbPionBlanc--;
       } else {
           Yote.nbPionNoir--;
       }
       dernierePriseMilieu = milieu;
       Yote.casePrise = null;
       dep.setBorder(Yote.empty);
       arr.setBorder(Yote.empty);

       if ((adverse == CouleurPion.blanc ? Yote.nbPionBlanc : Yote.nbPionNoir) == 0) {
           // plus aucun pion adverse : pas de deuxieme pion a prendre, la partie est finie
           majScores();
           finDePartie(p.getCouleur());
       } else {
           // le joueur doit maintenant choisir un deuxieme pion adverse a retirer (etat 2 gere dans Case)
           Yote.etat = 2;
       }
    }

    public void jouerCoup(Case dep, Case arr) {
       // valable aussi bien pour un pion du plateau que pour un pion pris dans le stock
       Pion p = dep.getPion();
       arr.setPion(p);
       dep.setPion(null);
       dep.setBorder(Yote.empty);
       arr.setBorder(Yote.empty);

       dernierePriseMilieu = null;
       Yote.casePrise = null;

       // au tour de l'autre joueur
       Yote.joueur = adversaire(p.getCouleur());
       Yote.etat = 0;
       Fenetre.boutonAnnuler.setEnabled(true);
    }


    public void annulerCoup(Case dep, Case arr) {
       // rien a annuler si aucun coup n'a ete joue
       if (dep == null || arr == null || !arr.isOccupe() || dep.isOccupe()) {
           return;
       }
       Pion p = arr.getPion();
       CouleurPion adverse = adversaire(p.getCouleur());

       // le pion revient sur sa case de depart
       dep.setPion(p);
       arr.setPion(null);

       // si c'etait une prise : on remet le pion saute et le deuxieme pion retire
       if (dernierePriseMilieu != null) {
           dernierePriseMilieu.setPion(new Pion(adverse));
           compterPion(adverse, 1);
           dernierePriseMilieu = null;
           if (Yote.casePrise != null && !Yote.casePrise.isOccupe()) {
               Yote.casePrise.setPion(new Pion(adverse));
               compterPion(adverse, 1);
           }
       }
       Yote.casePrise = null;

       dep.setBorder(Yote.empty);
       arr.setBorder(Yote.empty);
       majScores();

       // c'est de nouveau au joueur qui avait joue
       Yote.joueur = p.getCouleur();
       Yote.etat = 0;
       Fenetre.boutonAnnuler.setEnabled(false); // un seul coup annulable
    }

    public void reinitialiser() {
       // plateau vide
       for (int i = 0; i < 6; i++) {
           for (int j = 0; j < 5; j++) {
               monPlateau[i][j].setPion(null);
               monPlateau[i][j].setBorder(Yote.empty);
           }
       }
       // stocks remplis a nouveau (12 pions chacun)
       remplirStock(Yote.stockBlanc, CouleurPion.blanc);
       remplirStock(Yote.stockNoir, CouleurPion.noir);

       Yote.nbPionBlanc = 12;
       Yote.nbPionNoir = 12;
       majScores();

       Yote.joueur = CouleurPion.blanc;
       Yote.etat = 0;
       Yote.caseDep = null;
       Yote.caseArr = null;
       Yote.casePrise = null;
       dernierePriseMilieu = null;
       Fenetre.boutonAnnuler.setEnabled(false);

       if (Yote.fenetrePrincipale != null) {
           Yote.fenetrePrincipale.repaint();
           Yote.fenetrePrincipale.validate();
       }
    }

    // ---- methodes utilitaires ajoutees pour les methodes a completer ----

    private CouleurPion adversaire(CouleurPion c) {
        return (c == CouleurPion.blanc) ? CouleurPion.noir : CouleurPion.blanc;
    }

    private void compterPion(CouleurPion c, int delta) {
        if (c == CouleurPion.blanc) {
            Yote.nbPionBlanc += delta;
        } else {
            Yote.nbPionNoir += delta;
        }
    }

    private void majScores() {
        Yote.scoreBlanc.setText("Score Joueur Blanc \n " + Yote.nbPionBlanc);
        Yote.scoreNoir.setText("Score Joueur Noir \n" + Yote.nbPionNoir);
    }

    // remet un pion de la couleur donnee sur chaque case du stock
    private void remplirStock(StockPion stock, CouleurPion couleur) {
        if (stock == null) {
            return;
        }
        for (Component c : stock.getComponents()) {
            if (c instanceof Case) {
                ((Case) c).setPion(new Pion(couleur));
                ((Case) c).setBorder(Yote.empty);
            }
        }
    }

    // boite de dialogue de fin de partie (meme comportement que dans Case)
    private void finDePartie(CouleurPion gagnant) {
        String[] lesTextes = {"Recommencer", "Fermer le jeu"};
        int retour = JOptionPane.showOptionDialog(Yote.fenetrePrincipale,
                "Partie termin\u00e9e. Le joueur " + gagnant + " a gagn\u00e9 !", "Fin de jeu",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, lesTextes, lesTextes[0]);
        if (retour == 0) {
            reinitialiser();
        } else {
            Yote.fenetrePrincipale.dispose();
        }
    }

}
