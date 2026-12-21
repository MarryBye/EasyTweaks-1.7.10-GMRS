package com.marrybye.easytweaks.common.chest;

/**
 * Implemented by the transformed {@code TileEntityChest} to carry partner data that was loaded from NBT or received
 * from the server before the neighbouring chunk / tile entity is available. The value uses the same side codes as
 * {@link ChestRules}: 0 none, 1 X negative, 2 X positive, 3 Z negative, 4 Z positive.
 */
public interface ChestPartnerData {

    int easyTweaks$getPendingPartnerSide();

    void easyTweaks$setPendingPartnerSide(int side);
}
