package view;

import javax.swing.*;

public class MenuBar extends JMenuBar {

    private JMenu myFile;
    private JMenu myHelp;

    private JMenuItem mySaveRoute;


    private JMenuItem myLoadRoute;
    private JMenuItem myAbout;
    private JMenuItem myExit;
    private JMenuItem myInstructions;

    public MenuBar() {

        myFile = new JMenu("File");
        myHelp = new JMenu("Help");

        mySaveRoute = new JMenuItem("Save Route");
        myLoadRoute = new JMenuItem("Load Route");

        myAbout = new JMenuItem("About");
        myExit = new JMenuItem("Exit");
        myInstructions = new JMenuItem("Instructions");

        myFile.add(mySaveRoute);
        myFile.add(myLoadRoute);
        myFile.add(myExit);


        myHelp.add(myAbout);
        myHelp.add(myInstructions);

        add(myFile);
        add(myHelp);

        setVisible(true);

    }


    //getters

    public JMenuItem getMySaveRoute() {
        return mySaveRoute;
    }

    public JMenuItem getMyAbout() {
        return myAbout;
    }

    public JMenuItem getMyLoadRoute() {
        return myLoadRoute;
    }

    public JMenuItem getMyInstructions() {
        return myInstructions;
    }

    public JMenuItem getMyExit() {
        return myExit;
    }
}
