package core;

import edu.princeton.cs.algs4.StdDraw;
import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;
import utils.RandomUtils;

import java.awt.*;
import java.util.*;
import java.util.List;

public class World {
    private static final int WORLD_WIDTH = 100;
    private static final int WORLD_HEIGHT = 80;

    private static final int VIEW_WIDTH = 80;
    private static final int VIEW_HEIGHT = 50;

    private static final int NUM_ROOMS = 25;
    //If you want to randomize room numbers:
    //private static final int NUM_ROOMS = 15 + new Random().nextInt(10);
    private static final int HUD_HEIGHT = 2;

    private static Coordinate avatarPos;
    private static TETile[][] world;

    private static TETile avatarTile;

    private static int xBound = 0;
    private static int yBound = 0;

    public static void generateWorld(long seed) {
        Random RANDOM = new Random(seed);

        world = new TETile[WORLD_WIDTH][WORLD_HEIGHT];
        for (int x = 0; x < WORLD_WIDTH; x++)
            for (int y = 0; y < WORLD_HEIGHT; y++)
                world[x][y] = Tileset.NOTHING;

        boolean[][] isRoomWall = new boolean[WORLD_WIDTH][WORLD_HEIGHT];
        List<Room> rooms = new ArrayList<>();

        while (rooms.size() < NUM_ROOMS) {
            int w = RandomUtils.uniform(RANDOM, 6, 15);
            int h = RandomUtils.uniform(RANDOM, 6, 15);
            int x = RandomUtils.uniform(RANDOM, 1, WORLD_WIDTH - w - 1);
            int y = RandomUtils.uniform(RANDOM, 1, WORLD_HEIGHT - h - 1);

            Room newRoom = new Room(x, y, w, h);
            boolean overlaps = false;
            for (Room r : rooms) if (newRoom.overlaps(r)) overlaps = true;
            if (!overlaps) {
                rooms.add(newRoom);
                drawRoom(newRoom, isRoomWall);
            }
        }

        List<Room> connected = new ArrayList<>();
        List<Room> disconnected = new ArrayList<>(rooms);
        connected.add(disconnected.remove(0));
        List<Coordinate> hallwayFloors = new ArrayList<>();

        while (!disconnected.isEmpty()) {
            Edge best = null;
            for (Room c : connected)
                for (Room d : disconnected) {
                    Edge e = new Edge(c, d);
                    if (best == null || e.weight < best.weight) best = e;
                }
            if (best != null) {
                drawHallway(best.from.Coordinate, best.to.Coordinate, hallwayFloors);
                connected.add(best.to);
                disconnected.remove(best.to);
            }
        }
        drawHallwayWalls(hallwayFloors);

        placeColoredTilesets(rooms, RANDOM);

        Room start = rooms.get(0);
        avatarPos = new Coordinate(start.Coordinate.x, start.Coordinate.y);

        avatarTile = Tileset.AVATAR;
        world[avatarPos.x][avatarPos.y] = avatarTile;

        xBound = avatarPos.x - (VIEW_WIDTH / 2);
        yBound = avatarPos.y - (VIEW_HEIGHT / 2);

        Room end = rooms.get(rooms.size() - 1);
        world[end.Coordinate.x][end.Coordinate.y] = Tileset.LOCKED_DOOR;
    }

    private static void placeColoredTilesets(List<Room> rooms, Random random) {
        TETile[] coloredTiles = {
                Tileset.FLOWER, Tileset.GRASS, Tileset.WATER, Tileset.SAND, Tileset.MOUNTAIN, Tileset.TREE
        };

        int placed = 0;
        int attempts = 0;

        while (placed < 15 && attempts < 200) {
            attempts++;
            Room r = rooms.get(RandomUtils.uniform(random, rooms.size()));

            int x = RandomUtils.uniform(random, r.x + 1, r.x + r.w - 1);
            int y = RandomUtils.uniform(random, r.y + 1, r.y + r.h - 1);

            if (world[x][y].equals(Tileset.FLOOR)) {
                TETile randomTile = coloredTiles[RandomUtils.uniform(random, coloredTiles.length)];
                world[x][y] = randomTile;
                placed++;
            }
        }
    }

    public static void createWorld(TERenderer ter) {
        mouseScroll();
        cameraBoundary();

        TETile[][] viewFrame = new TETile[VIEW_WIDTH][VIEW_HEIGHT];
        for (int x = 0; x < VIEW_WIDTH; x++) {
            for (int y = 0; y < VIEW_HEIGHT; y++) {
                int worldX = x + xBound;
                int worldY = y + yBound;
                if (worldX >= 0 && worldX < WORLD_WIDTH && worldY >= 0 && worldY < WORLD_HEIGHT) {
                    viewFrame[x][y] = world[worldX][worldY];
                } else {
                    viewFrame[x][y] = Tileset.NOTHING;
                }
            }
        }

        ter.renderFrame(viewFrame);
        drawHUD();
    }

    private static void mouseScroll() {
        double mouseX = StdDraw.mouseX();
        double mouseY = StdDraw.mouseY();
        double threshold = 3.0;
        int step = 1;

        if (mouseX < threshold) {
            xBound -= step;
        }
        else if (mouseX > VIEW_WIDTH - threshold) {
            xBound += step;
        }

        if (mouseY < threshold) {
            yBound -= step;
        }
        else if (mouseY > VIEW_HEIGHT - threshold) {
            yBound += step;
        }
    }

    private static void cameraBoundary() {
        if (xBound < 0) {
            xBound = 0;
        }
        if (yBound < 0) {
            yBound = 0;
        }
        if (xBound > WORLD_WIDTH - VIEW_WIDTH) {
            xBound = WORLD_WIDTH - VIEW_WIDTH;
        }
        if (yBound > WORLD_HEIGHT - VIEW_HEIGHT) {
            yBound = WORLD_HEIGHT - VIEW_HEIGHT;
        }
    }

    public static void scrollCamera(int dx, int dy) {
        xBound += dx;
        yBound += dy;
    }

    private static void drawHUD() {
        StdDraw.setPenColor(Color.BLACK);
        StdDraw.filledRectangle(VIEW_WIDTH / 2.0, VIEW_HEIGHT + 1, VIEW_WIDTH / 2.0, HUD_HEIGHT / 2.0);
        StdDraw.setPenColor(Color.WHITE);

        int mouseX = (int) StdDraw.mouseX();
        int mouseY = (int) StdDraw.mouseY();

        int worldX = mouseX + xBound;
        int worldY = mouseY + yBound;

        String tileId = "Out of bounds";

        if (worldX >= 0 && worldX < WORLD_WIDTH && worldY >= 0 && worldY < WORLD_HEIGHT) {
            if (mouseY < VIEW_HEIGHT) {
                tileId = world[worldX][worldY].description();
            } else {
                tileId = "HUD";
            }
        }

        StdDraw.textLeft(0.5, VIEW_HEIGHT + 1, "Tile: " + tileId + " | Moving Keys: W/A/S/D");
    }

    public static void moveAvatar(char inputChar) {
        char dir = Character.toUpperCase(inputChar);
        stepAvatar(dir);
        xBound = avatarPos.x - (VIEW_WIDTH / 2);
        yBound = avatarPos.y - (VIEW_HEIGHT / 2);
    }

    private static void stepAvatar(char dir) {
        int dx = 0, dy = 0;
        if (dir == 'W') {
            dy = 1;
        } else if (dir == 'S') {
            dy = -1;
        } else if (dir == 'A') {
            dx = -1;
        } else if (dir == 'D') {
            dx = 1;
        }
        attemptMove(dx, dy);
    }

    private static boolean attemptMove(int dx, int dy) {
        int newX = avatarPos.x + dx;
        int newY = avatarPos.y + dy;

        if (newX < 0 || newX >= WORLD_WIDTH || newY < 0 || newY >= WORLD_HEIGHT) return false;

        TETile targetTile = world[newX][newY];

        boolean isWalkable = targetTile.equals(Tileset.FLOOR) || isColoredTile(targetTile);

        if (world[newX][newY] == Tileset.WALL || world[newX][newY] == Tileset.LOCKED_DOOR) {
            return false;
        }

        if (!isWalkable) return false;

        if (isColoredTile(targetTile)) {
            avatarTile = new TETile(avatarTile, targetTile.textColor);
        }

        world[avatarPos.x][avatarPos.y] = Tileset.FLOOR;
        avatarPos.x = newX;
        avatarPos.y = newY;
        world[newX][newY] = avatarTile;

        return true;
    }

    private static boolean isColoredTile(TETile t) {
        String d = t.description();
        return d.equals("flower") || d.equals("grass") || d.equals("water") || d.equals("sand") || d.equals("mountain") || d.equals("tree");
    }

    private static void drawRoom(Room r, boolean[][] isRoomWall) {
        for (int x = r.x; x < r.x + r.w; x++)
            for (int y = r.y; y < r.y + r.h; y++)
                if (x == r.x || x == r.x + r.w - 1 || y == r.y || y == r.y + r.h - 1) {
                    world[x][y] = Tileset.WALL;
                    isRoomWall[x][y] = true;
                } else world[x][y] = Tileset.FLOOR;
    }

    private static void drawHallway(Coordinate c1, Coordinate c2, List<Coordinate> floors) {
        int x = c1.x, y = c1.y;
        while (x != c2.x) { drawFloor(x, y, floors); x += (c2.x > x) ? 1 : -1; }
        drawFloor(x, y, floors);
        while (y != c2.y) { drawFloor(x, y, floors); y += (c2.y > y) ? 1 : -1; }
        drawFloor(x, y, floors);
    }

    private static void drawFloor(int x, int y, List<Coordinate> floors) {
        if (world[x][y] != Tileset.FLOOR) {
            world[x][y] = Tileset.FLOOR;
            floors.add(new Coordinate(x, y));
        }
    }

    private static void drawHallwayWalls(List<Coordinate> floors) {
        for (Coordinate p : floors)
            for (int x = -1; x <= 1; x++)
                for (int y = -1; y <= 1; y++) {
                    int nx = p.x + x, ny = p.y + y;
                    if (nx >= 0 && nx < WORLD_WIDTH && ny >= 0 && ny < WORLD_HEIGHT)
                        if (world[nx][ny] == Tileset.NOTHING) world[nx][ny] = Tileset.WALL;
                }
    }

    private static class Coordinate {
        int x, y;

        Coordinate(int x, int y) {
            this.x = x; this.y = y;
        }

        public double distance(Coordinate other) {
            return Math.sqrt(Math.pow(this.x - other.x, 2) + Math.pow(this.y - other.y, 2));
        }
    }

    private static class Room { int x, y, w, h;
        Coordinate Coordinate;

        Room(int x, int y, int w, int h) {
            this.x = x; this.y = y; this.w = w; this.h = h;
            Coordinate = new Coordinate(x + w / 2, y + h / 2);
        }

        boolean overlaps(Room o) {
            return this.x <= o.x + o.w && this.x + this.w >= o.x && this.y <= o.y + o.h && this.y + this.h >= o.y;
        }
    }

    private static class Edge implements Comparable<Edge> {
        Room from, to;
        double weight;

        Edge(Room from, Room to) {
            this.from = from; this.to = to; weight = from.Coordinate.distance(to.Coordinate);
        }

        private double distance(Coordinate a, Coordinate b) {
            return Math.sqrt(Math.pow(a.x - b.x, 2) + Math.pow(a.y - b.y, 2));
        }

        @Override
        public int compareTo(Edge o) {
            return Double.compare(weight, o.weight);
        }
    }
}