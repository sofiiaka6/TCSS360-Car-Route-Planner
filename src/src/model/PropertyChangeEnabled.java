package model;

import java.beans.PropertyChangeListener;

public interface PropertyChangeEnabled {
    void addPropertyChangeListener(PropertyChangeListener listener);

    void removePropertyChangeListener(PropertyChangeListener listener);
}