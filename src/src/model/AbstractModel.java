package model;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;


// to avoid duplicate code since we don't have a "main" model class (multiple classes need propertychanges)
public abstract class AbstractModel implements DatabaseManager.PropertyChangeEnabled {

    protected final PropertyChangeSupport myChanges = new PropertyChangeSupport(this);


    @Override
    public void addPropertyChangeListener(final PropertyChangeListener theListener) {
        myChanges.addPropertyChangeListener(theListener);
    }

    @Override
    public void removePropertyChangeListener(final PropertyChangeListener theListener) {
        myChanges.removePropertyChangeListener(theListener);
    }
}
