import view.PlannerDashboard;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class CarPlannerController implements PropertyChangeListener {
   //add all classes that need listeners
    private PlannerDashboard myPlannerDashboard;



    public CarPlannerController() {

        myPlannerDashboard.addPropertyChangeListener(this);

    }

    @Override
    public void propertyChange(PropertyChangeEvent theEvent) {

      //  switch (theEvent.getPropertyName()) {

          //  case: "route" -> myPlannerDashboard. (theEvent.getNewValue());

        }

    }



