package edu.campus.maintenance.support;

/** Explicit development failure; never substitute a successful business result. */
public final class FeatureNotImplementedException extends UnsupportedOperationException {
    public FeatureNotImplementedException(String operation) {
        super("TODO: " + operation + " 尚未實作；未建立案件，也未發送通知。");
    }
}
