package edu.campus.maintenance.support;

/** Explicit development failure; never substitute a successful business result. */
public final class FeatureNotImplementedException extends UnsupportedOperationException {
    public FeatureNotImplementedException(String operation) {
        super(operation + " 尚未開放或未獲授權；未建立案件，也未發送通知。");
    }
}
