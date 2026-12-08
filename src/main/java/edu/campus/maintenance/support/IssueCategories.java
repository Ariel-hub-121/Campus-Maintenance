package edu.campus.maintenance.support;

import java.util.List;

/** Implementation constants only. Domain issueCategory remains String, not an enum. */
public final class IssueCategories {
    public static final String ELECTRICAL = "ELECTRICAL";
    public static final String LIGHTING = "LIGHTING";
    public static final String AIR_CONDITIONING = "AIR_CONDITIONING";
    public static final String FURNITURE = "FURNITURE";
    public static final String NETWORK = "NETWORK";
    public static final String OTHER = "OTHER";
    public static final List<String> VALUES = List.of(
            ELECTRICAL, LIGHTING, AIR_CONDITIONING, FURNITURE, NETWORK, OTHER);
    private IssueCategories() { }
}
