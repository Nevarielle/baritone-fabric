/*
 * This file is part of Baritone.
 *
 * Baritone is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Baritone is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Baritone.  If not, see <https://www.gnu.org/licenses/>.
 */

package baritone.pathing.movement;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class WaterloggedSolidTopTest {

    @BeforeClass
    public static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static BlockState slab(SlabType type, boolean waterlogged) {
        return Blocks.QUARTZ_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, type).setValue(BlockStateProperties.WATERLOGGED, waterlogged);
    }

    @Test
    public void frostWalkerOnlyFreezesOpenWaterSources() {
        BlockState water = Blocks.WATER.defaultBlockState();
        assertTrue(MovementHelper.canFreezeWithFrostWalker(water));
        assertFalse(MovementHelper.canFreezeWithFrostWalker(slab(SlabType.BOTTOM, true)));
        assertFalse(MovementHelper.canFreezeWithFrostWalker(water.setValue(LiquidBlock.LEVEL, 1)));
        assertFalse(MovementHelper.canFreezeWithFrostWalker(water.setValue(LiquidBlock.LEVEL, 8)));
        assertFalse(MovementHelper.canFreezeWithFrostWalker(Blocks.LAVA.defaultBlockState()));
    }

    @Test
    public void sourceFlowAndFallingFluidKeepTheirType() {
        for (int level : new int[]{0, 1, 8}) {
            BlockState water = Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, level);
            BlockState lava = Blocks.LAVA.defaultBlockState().setValue(LiquidBlock.LEVEL, level);
            assertTrue(MovementHelper.isWater(water));
            assertFalse(MovementHelper.isLava(water));
            assertTrue(MovementHelper.isLava(lava));
            assertFalse(MovementHelper.isWater(lava));
        }
    }

    @Test
    public void waterloggedTopSlabIsSolidTop() {
        assertTrue(MovementHelper.isWater(slab(SlabType.TOP, true)));
        assertTrue(MovementHelper.isWaterloggedSolidTop(slab(SlabType.TOP, true)));
    }

    @Test
    public void otherBlocksAreNot() {
        assertFalse(MovementHelper.isWaterloggedSolidTop(slab(SlabType.TOP, false)));
        assertFalse(MovementHelper.isWaterloggedSolidTop(slab(SlabType.BOTTOM, true)));
        assertFalse(MovementHelper.isWaterloggedSolidTop(Blocks.WATER.defaultBlockState()));
        assertFalse(MovementHelper.isWaterloggedSolidTop(Blocks.STONE.defaultBlockState()));
    }
}
