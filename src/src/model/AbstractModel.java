package model;

import java.beans.PropertyChangeSupport;

public abstract class AbstractModel {
    protected PropertyChangeSupport myChanges = new PropertyChangeSupport(this);
}