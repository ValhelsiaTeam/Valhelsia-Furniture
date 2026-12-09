package net.valhelsia.valhelsia_furniture.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.valhelsia.valhelsia_furniture.common.block.properties.ModBlockStateProperties;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.UnaryOperator;

/**
 * @author Valhelsia Team
 * @since 2022-01-02
 */
public class TableBlock extends Block implements SimpleWaterloggedBlock, FurnitureBlock {

    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;
    private static final BooleanProperty ROTATED = ModBlockStateProperties.ROTATED;

    private static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public static final EnumMap<Direction, BooleanProperty> PROPERTY_BY_DIRECTION = Util.make(new EnumMap<>(Direction.class), map -> {
        map.put(Direction.NORTH, NORTH);
        map.put(Direction.EAST, EAST);
        map.put(Direction.SOUTH, SOUTH);
        map.put(Direction.WEST, WEST);
    });

    private static final VoxelShape TOP_SHAPE = Block.box(0.0D, 12.0D, 0.0D, 16.0D, 16.0D, 16.0D);
    private static final VoxelShape LEG_NW = Block.box(1.0D, 0.0D, 1.0D, 4.0D, 12.0D, 4.0D);
    private static final VoxelShape LEG_NE = Block.box(12.0D, 0.0D, 1.0D, 15.0D, 12.0D, 4.0D);
    private static final VoxelShape LEG_SW = Block.box(1.0D, 0.0D, 12.0D, 4.0D, 12.0D, 15.0D);
    private static final VoxelShape LEG_SE = Block.box(12.0D, 0.0D, 12.0D, 15.0D, 12.0D, 15.0D);

    private static final VoxelShape[] SHAPES = Util.make(new VoxelShape[16], shapes -> {
        for (int mask = 0; mask < 16; mask++) {
            boolean north = (mask & 1) != 0;
            boolean east = (mask & 2) != 0;
            boolean south = (mask & 4) != 0;
            boolean west = (mask & 8) != 0;

            VoxelShape shape = TOP_SHAPE;

            if (!north && !west) {
                shape = Shapes.or(shape, LEG_NW);
            }
            if (!north && !east) {
                shape = Shapes.or(shape, LEG_NE);
            }
            if (!south && !west) {
                shape = Shapes.or(shape, LEG_SW);
            }
            if (!south && !east) {
                shape = Shapes.or(shape, LEG_SE);
            }

            if (!north) {
                shape = Shapes.or(shape, Block.box(west ? 0.0D : 4.0D, 9.0D, 2.0D, east ? 16.0D : 12.0D, 12.0D, 3.0D));
            }
            if (!south) {
                shape = Shapes.or(shape, Block.box(west ? 0.0D : 4.0D, 9.0D, 13.0D, east ? 16.0D : 12.0D, 12.0D, 14.0D));
            }
            if (!west) {
                shape = Shapes.or(shape, Block.box(2.0D, 9.0D, north ? 0.0D : 4.0D, 3.0D, 12.0D, south ? 16.0D : 12.0D));
            }
            if (!east) {
                shape = Shapes.or(shape, Block.box(13.0D, 9.0D, north ? 0.0D : 4.0D, 14.0D, 12.0D, south ? 16.0D : 12.0D));
            }

            shapes[mask] = shape.optimize();
        }
    });

    private static final int MERGE_UPDATE_FLAGS = Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE;

    private final Function<BlockState, VoxelShape> shapesCache;
    private final WoodType woodType;

    public TableBlock(WoodType woodType, Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any()
                .setValue(NORTH, false)
                .setValue(EAST, false)
                .setValue(SOUTH, false)
                .setValue(WEST, false)
                .setValue(ROTATED, false)
                .setValue(WATERLOGGED, false)
        );
        this.shapesCache = this.getShapeForEachState(TableBlock::getShapeForState);
        this.woodType = woodType;
    }

    private static VoxelShape getShapeForState(BlockState state) {
        int mask = (state.getValue(NORTH) ? 1 : 0)
                | (state.getValue(EAST) ? 2 : 0)
                | (state.getValue(SOUTH) ? 4 : 0)
                | (state.getValue(WEST) ? 8 : 0);
        return SHAPES[mask];
    }

    @NotNull
    @Override
    public VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return this.shapesCache.apply(state);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(@NotNull BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        boolean waterlogged = level.getFluidState(pos).getType() == Fluids.WATER;
        boolean rotated = context.getHorizontalDirection().getAxis() == Direction.Axis.X;

        return this.defaultBlockState()
                .setValue(ROTATED, rotated)
                .setValue(WATERLOGGED, waterlogged);
    }

    @Override
    protected void onPlace(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);

        if (!level.isClientSide() && !oldState.is(state.getBlock())) {
            this.tryMerge(level, pos);
        }
    }

    private static boolean isConnectedInDirection(BlockState state, Direction direction) {
        return state.getBlock() instanceof TableBlock && state.getValue(PROPERTY_BY_DIRECTION.get(direction));
    }

    private void tryMerge(Level level, BlockPos pos) {
        TableBounds currentBounds = TableBounds.of(level, pos);

        boolean merged;
        do {
            merged = false;

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos adjacentPos = currentBounds.adjacentOrigin(direction);

                if (!(level.getBlockState(adjacentPos).getBlock() instanceof TableBlock)) {
                    continue;
                }

                TableBounds neighborBounds = TableBounds.of(level, adjacentPos);

                if (currentBounds.canMergeWith(neighborBounds, direction)) {
                    this.connectSeam(level, currentBounds, direction);
                    currentBounds = currentBounds.mergeWith(neighborBounds);
                    merged = true;
                    break;
                }
            }
        } while (merged);
    }

    private void connectSeam(Level level, TableBounds bounds, Direction direction) {
        BooleanProperty property = PROPERTY_BY_DIRECTION.get(direction);
        BooleanProperty oppositeProperty = PROPERTY_BY_DIRECTION.get(direction.getOpposite());

        for (BlockPos edgePos : bounds.edgePositions(direction)) {
            BlockPos neighborPos = edgePos.relative(direction);
            BlockState edgeState = level.getBlockState(edgePos);
            BlockState neighborState = level.getBlockState(neighborPos);

            if (edgeState.getBlock() instanceof TableBlock && neighborState.getBlock() instanceof TableBlock) {
                level.setBlock(edgePos, edgeState.setValue(property, true), MERGE_UPDATE_FLAGS);
                level.setBlock(neighborPos, neighborState.setValue(oppositeProperty, true), MERGE_UPDATE_FLAGS);
            }
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        this.tryMerge(level, pos);
    }

    @Override
    public boolean useShapeForLightOcclusion(@NotNull BlockState state) {
        return true;
    }

    @Override
    protected @NotNull BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess tickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource randomSource) {
        if (state.getValue(WATERLOGGED)) {
            tickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        if (direction.getAxis() == Direction.Axis.Y) {
            return state;
        }

        BooleanProperty property = PROPERTY_BY_DIRECTION.get(direction);

        if (!state.getValue(property)) {
            return state;
        }

        BlockState updatedState = state;

        if (!isConnectedInDirection(neighborState, direction.getOpposite())) {
            updatedState = updatedState.setValue(property, false);
        } else {
            updatedState = propagateDisconnection(updatedState, neighborState, direction.getClockWise());
            updatedState = propagateDisconnection(updatedState, neighborState, direction.getCounterClockWise());
        }

        if (updatedState != state) {
            tickAccess.scheduleTick(pos, this, 1);
        }

        return updatedState;
    }

    private static BlockState propagateDisconnection(BlockState state, BlockState neighborState, Direction direction) {
        BooleanProperty property = PROPERTY_BY_DIRECTION.get(direction);

        if (state.getValue(property) && !neighborState.getValue(property)) {
            return state.setValue(property, false);
        }

        return state;
    }

    public WoodType getWoodType() {
        return this.woodType;
    }

    @NotNull
    @Override
    public BlockState rotate(@NotNull BlockState state, @NotNull Rotation rotation) {
        BlockState rotatedState = remapConnections(state, rotation::rotate);

        if (rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90) {
            rotatedState = rotatedState.cycle(ROTATED);
        }

        return rotatedState;
    }

    @NotNull
    @Override
    public BlockState mirror(@NotNull BlockState state, @NotNull Mirror mirror) {
        return remapConnections(state, mirror::mirror);
    }

    private static BlockState remapConnections(BlockState state, UnaryOperator<Direction> directionMapper) {
        BlockState remapped = state;

        for (Map.Entry<Direction, BooleanProperty> entry : PROPERTY_BY_DIRECTION.entrySet()) {
            BooleanProperty targetProperty = PROPERTY_BY_DIRECTION.get(directionMapper.apply(entry.getKey()));
            remapped = remapped.setValue(targetProperty, state.getValue(entry.getValue()));
        }

        return remapped;
    }

    @Override
    protected void createBlockStateDefinition(@NotNull StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, ROTATED, WATERLOGGED);
    }

    @NotNull
    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public Type getType() {
        return Type.TABLE;
    }

    private record TableBounds(int y, int minX, int maxX, int minZ, int maxZ) {

        static TableBounds of(Level level, BlockPos origin) {
            int west = findExtent(level, origin, Direction.WEST);
            int east = findExtent(level, origin, Direction.EAST);
            int north = findExtent(level, origin, Direction.NORTH);
            int south = findExtent(level, origin, Direction.SOUTH);

            return new TableBounds(
                    origin.getY(),
                    origin.getX() - west,
                    origin.getX() + east,
                    origin.getZ() - north,
                    origin.getZ() + south
            );
        }

        private static int findExtent(Level level, BlockPos origin, Direction direction) {
            BlockPos currentPos = origin;
            BlockState currentState = level.getBlockState(currentPos);
            int steps = 0;

            while (isConnectedInDirection(currentState, direction)) {
                BlockPos nextPos = currentPos.relative(direction);
                BlockState nextState = level.getBlockState(nextPos);

                if (!isConnectedInDirection(nextState, direction.getOpposite())) {
                    break;
                }

                currentPos = nextPos;
                currentState = nextState;
                steps++;
            }

            return steps;
        }

        BlockPos adjacentOrigin(Direction direction) {
            return switch (direction) {
                case NORTH -> new BlockPos(this.minX, this.y, this.minZ - 1);
                case SOUTH -> new BlockPos(this.minX, this.y, this.maxZ + 1);
                case WEST -> new BlockPos(this.minX - 1, this.y, this.minZ);
                case EAST -> new BlockPos(this.maxX + 1, this.y, this.minZ);
                default -> throw new IllegalArgumentException("Expected horizontal direction: " + direction);
            };
        }

        Iterable<BlockPos> edgePositions(Direction direction) {
            return switch (direction) {
                case NORTH -> BlockPos.betweenClosed(this.minX, this.y, this.minZ, this.maxX, this.y, this.minZ);
                case SOUTH -> BlockPos.betweenClosed(this.minX, this.y, this.maxZ, this.maxX, this.y, this.maxZ);
                case WEST -> BlockPos.betweenClosed(this.minX, this.y, this.minZ, this.minX, this.y, this.maxZ);
                case EAST -> BlockPos.betweenClosed(this.maxX, this.y, this.minZ, this.maxX, this.y, this.maxZ);
                default -> throw new IllegalArgumentException("Expected horizontal direction: " + direction);
            };
        }

        boolean canMergeWith(TableBounds other, Direction direction) {
            return switch (direction) {
                case NORTH -> this.minX == other.minX && this.maxX == other.maxX && other.maxZ == this.minZ - 1;
                case SOUTH -> this.minX == other.minX && this.maxX == other.maxX && other.minZ == this.maxZ + 1;
                case WEST -> this.minZ == other.minZ && this.maxZ == other.maxZ && other.maxX == this.minX - 1;
                case EAST -> this.minZ == other.minZ && this.maxZ == other.maxZ && other.minX == this.maxX + 1;
                default -> false;
            };
        }

        TableBounds mergeWith(TableBounds other) {
            return new TableBounds(
                    this.y,
                    Math.min(this.minX, other.minX),
                    Math.max(this.maxX, other.maxX),
                    Math.min(this.minZ, other.minZ),
                    Math.max(this.maxZ, other.maxZ)
            );
        }
    }
}
