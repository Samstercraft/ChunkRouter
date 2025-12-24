package samstercraft.tilegame.chunkrouter.wordgen;

import net.minecraft.util.math.BlockPos;
import samstercraft.tilegame.chunkrouter.ChunkRouter;

import java.util.*;

public class StandardTileGenerator extends AbstractTileGenerator {

    private static final int maxPopulationAttempts = 1000000;

    public static final int DOWN = 1;
    public static final int RIGHT = 1;
    public static final int UP = -1;
    public static final int LEFT = -1;

    private static final List<int[]> allDirectionOptions = new ArrayList<>();

    static {
        allDirectionOptions.add(new int[]{DOWN, RIGHT});
        allDirectionOptions.add(new int[]{DOWN, LEFT});
        allDirectionOptions.add(new int[]{UP, RIGHT});
        allDirectionOptions.add(new int[]{UP, LEFT});
    }

    // instanced variables for easy access, should be defined during and set to null after generateTiles()
    // translation: I can't be bothered to make it better
    // and don't even think about making me use an enum for the above

    private int[][] map = null;
    private Random random;
    private int[] tileCounts;
    private Integer numTiles = null;

    public StandardTileGenerator(int tileLength, int mapWidth, int mapLength, int scale, int defaultTileID) {
        super(tileLength, mapWidth, mapLength, scale, defaultTileID);
    }

    public StandardTileGenerator(int tileLength, int mapWidth, int mapLength, int scale) {
        super(tileLength, mapWidth, mapLength, scale);
    }

    public StandardTileGenerator(int tileLength, int mapLength, int scale) {
        super(tileLength, mapLength, scale);
    }

    public StandardTileGenerator(int tileLength, int mapLength) {
        super(tileLength, mapLength);
    }

    public StandardTileGenerator() {
    }

    @Override
    public int[][] generateTiles(int maxTileID) {
        map = new int[mapWidth][mapLength];
        random = new Random(seed);
        tileCounts = new int[maxTileID+1];
        this.numTiles = tileCounts.length;

        int xBoundLower;
        int zBoundLower;
        int xBoundUpper;
        int zBoundUpper;

        // TODO: simplify this

        switch (random.nextInt(4)) {
            case 0:
                populateNextTile(0, 0, DOWN, RIGHT);
                xBoundLower = 0;
                xBoundUpper = tileLength + 1;
                zBoundLower = 0;
                zBoundUpper = tileLength + 1;
                break;
            case 1:
                populateNextTile(mapLength - 1, 0, UP, RIGHT);
                xBoundLower = mapLength - (tileLength + 1);
                xBoundUpper = mapLength;
                zBoundLower = 0;
                zBoundUpper = tileLength + 1;
                break;
            case 2:
                populateNextTile(mapLength-1, mapLength-1 ,UP , LEFT);
                xBoundLower = mapLength - (tileLength + 1);
                xBoundUpper = mapLength;
                zBoundLower = mapLength - (tileLength + 1);
                zBoundUpper = mapLength;
                break;
            case 3:
                populateNextTile(0, mapLength-1, DOWN, LEFT);
                xBoundLower = 0;
                xBoundUpper = tileLength + 1;
                zBoundLower = mapLength - (tileLength + 1);
                zBoundUpper = mapLength;
                break;
            default: throw new IllegalStateException("Switch broke");
        }

        List<int[]> directionOptions;

        int expandInterval = maxPopulationAttempts / mapLength / 4;

        for(int i = 0; i < maxPopulationAttempts; i++) {

            // TODO: maybe replace with anchor-based generation, log an anchor for
            //  each generated tile and generate near random anchors

            if (i % expandInterval == 0) {
                if (xBoundLower > 0) {xBoundLower --;}
                if (zBoundLower > 0) {zBoundLower --;}
                if (xBoundUpper < mapLength) {xBoundUpper ++;}
                if (zBoundUpper < mapLength) {zBoundUpper ++;}
            }

            int tryX = xBoundLower + random.nextInt(xBoundUpper - xBoundLower);
            int tryZ = zBoundLower + random.nextInt(zBoundUpper - zBoundLower);

            if(!isWater(tryX,tryZ)) {continue;}
            if(countLandInRegion(tryX-1,tryZ-1,tryX+1,tryZ+1) == 0) {continue;}

            directionOptions = getDirectionOptions(tryX, tryZ);

            if(directionOptions.size() == 0) {continue;}

            int directionIndex = random.nextInt(directionOptions.size());

            populateNextTile(tryX, tryZ, directionOptions.get(directionIndex)[0], directionOptions.get(directionIndex)[1]);
        }

        int[][] scaledMap = scale(map, scale);

        this.map = null;
        this.random = null;
        this.tileCounts = null;
        this.numTiles = null;

        ChunkRouter.logger.warn("Generated map:");

        for (int[] ints : scaledMap) {
            String str = "";
                    for(int a : ints) {
                        str += a;
                    }
            ChunkRouter.logger.warn(str);
        }

        return scaledMap;
    }

    int getRandomTileIndex() {
        int nextInt = random.nextInt(numTiles);
        return nextInt != defaultTileID ? nextInt : getRandomTileIndex();
    }

    int getNextTileIndex(int x, int z, int xDirection, int zDirection) {

        int distance = tileLength + 1;

        int cx = x - xDirection;
        int cz = z - zDirection;

        ArrayList<Integer> possibleTiles = new ArrayList<>();

        for (Integer i = 0; i < numTiles; i++) {
            possibleTiles.add(i);
        }

        possibleTiles.remove(Integer.valueOf(defaultTileID));

        for (int segment = 0; segment < 4; segment++) {
            for (int i = 0; i < distance; i++) {
                if (!indexInRange(cx, cz)) {continue;}

                if (possibleTiles.contains(map[cx][cz])) {
                    possibleTiles.remove(Integer.valueOf(map[cx][cz]));
                }

                switch (segment) {
                    case 0:
                        cx += xDirection;
                        break;
                    case 1:
                        cz += zDirection;
                        break;
                    case 2:
                        cx -= xDirection;
                        break;
                    case 3:
                        cz -= zDirection;
                        break;
                }
            }
        }

        int index;

        if (possibleTiles.size() == 0) {
            ChunkRouter.logger.warn("Ran out of tile options");
            index = defaultTileID;
        } else {
            index = possibleTiles.get((int) random.nextInt(possibleTiles.size()));
        }

        int min = Integer.MAX_VALUE;
        for (int i = 0; i < tileCounts.length; i++) {
            if (i == defaultTileID) {continue;}
            if (tileCounts[i] < min) {
                min = tileCounts[i];
            }
        }

        for (int attempts = 0; attempts < 2000; attempts++) {
            if (tileCounts[index] > min + 2) {
                possibleTiles.remove(Integer.valueOf(index));
                if(possibleTiles.size() == 0) {break;}
                index = possibleTiles.get((int) random.nextInt(possibleTiles.size()));
                if(attempts >= 1999) {
                    ChunkRouter.logger.warn("Generating invalid tile");
                }
            } else {
                break;
            }
        }

        return index;
    }

    private void populateTile(int id, int x, int z, int xDirection, int zDirection) {
        if (xDirection * xDirection != 1 || zDirection * zDirection != 1) {throw new IllegalArgumentException("Illegal directions: " + xDirection + ", " + zDirection);}
        for (int i = 0; i < tileLength; i++) {
            for (int j = 0; j < tileLength; j++) {
                map[x+i*xDirection][z+j*zDirection] = id;
            }
        }
        tileCounts[id]++;
    }

    private void populateNextTile(int x, int z, int xDirection, int zDirection) {
        populateTile(getNextTileIndex(x, z, xDirection, zDirection), x, z, xDirection, zDirection);
    }

    private boolean indexInRange(int x, int z) {
        return x >= 0 && z >= 0 && x < mapWidth && z < mapLength;
    }

    // I would refactor isWater to isDefaultTile, but then countLandInRegion wouldn't make sense
    // I have decided to just leave it. Water will be analogous to the default tile here
    private boolean isWater(int x, int z) {
        if(indexInRange(x,z)){
            return map[x][z] == 0;
        }
        return false;
    }
    private int countWaterInRegion(int xMin, int xMax, int zMin, int zMax) {

        if(xMax < xMin) {int temp = xMax; xMax = xMin; xMin = temp;}
        if(zMax < zMin) {int temp = zMax; zMax = zMin; zMin = temp;}

        int out = 0;
        for (int x = xMin; x <= xMax; x++) {
            for (int z = zMin; z <= zMax; z++) {
                if (isWater(x, z)) {
                    out++;
                }
            }
        }
        return out;
    }

    private int countLandInRegion(int xMin, int xMax, int zMin, int zMax) {
        int tilesInRegion = (Math.abs(xMax - xMin) + 1) * (Math.abs(zMax - zMin) + 1);
        int waterInRegion = countWaterInRegion(xMin, xMax, zMin, zMax);
        return tilesInRegion - waterInRegion;
    }

    private ArrayList<int[]> getDirectionOptions(int tryX, int tryZ) {
        ArrayList<int[]> directionOptions = new ArrayList<>();
        for (int[] option : allDirectionOptions) {
            int dirX = option[0];
            int dirZ = option[1];

            if (
                !indexInRange(tryX + dirX * (tileLength-1), tryZ + dirZ * (tileLength-1)) ||
                !indexInRange(tryX - dirX, tryZ - dirZ) ||
                countWaterInRegion(tryX,tryX + dirX * (tileLength-1), tryZ,tryZ + dirZ * (tileLength-1)) != tileLength * tileLength
            )   {continue;}

            // amount of land bordering various sides of the new area, ignoring corners
            int borderingLandInnerSideX = countLandInRegion(tryX - dirX, tryX - dirX, tryZ,tryZ + dirZ * (tileLength-1));
            int borderingLandInnerSideZ = countLandInRegion(tryX, tryX + dirX * (tileLength-1), tryZ - dirZ,tryZ - dirZ);

            // tile needs to partially border an existing tile
            if (!( borderingLandInnerSideZ > 0 || borderingLandInnerSideX > 0 )) {continue;}

            int borderingLandOuterSideX = indexInRange(tryX + dirX * tileLength, tryZ)
                    ? countLandInRegion(tryX + dirX * tileLength,tryX + dirX * tileLength, tryZ,tryZ + dirZ * (tileLength-1))
                    : -1;

            int borderingLandOuterSideZ = indexInRange(tryX + dirX * tileLength, tryZ)
                    ? countLandInRegion(tryX, tryX + dirX * (tileLength-1),tryZ + dirZ * tileLength,tryZ + dirZ * tileLength)
                    : -1;

            if(
                    // tile shouldn't completely border another tile on any side
                    borderingLandInnerSideX < tileLength &&
                    borderingLandInnerSideZ < tileLength &&
                    borderingLandOuterSideX < tileLength &&
                    borderingLandOuterSideZ < tileLength
            ) {
                directionOptions.add(option);
            }
        }
        return directionOptions;
    }

    private static int[][] scale(int[][] mapIn, int scale) {
        if (scale == 1) {return mapIn;}
        if (scale < 1) {throw new IllegalArgumentException("Invalid scale: " + scale);}
        if (mapIn.length == 0 || mapIn[0].length == 0) {throw new IllegalArgumentException("Empty or invalid map");}
        for (int[] ints : mapIn) {
            if (ints.length != mapIn[0].length) {
                throw new IllegalArgumentException("Map must be rectangular");
            }
        }

        int[][] mapOut = new int[mapIn.length * scale][mapIn[0].length * scale];

        for (int i = 0; i < mapIn.length; i++) {
            for (int j = 0; j < mapIn[0].length; j++) {
                for (int k = 0; k < scale; k++) {
                    for (int l = 0; l < scale; l++) {
                        mapOut[i*scale+k][j*scale+l] = mapIn[i][j];
                    }
                }
            }
        }

        return mapOut;
    }
}