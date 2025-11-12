import java.util.*;

class Box implements Comparable<Box> {
    int x, y;
    int tx, ty;
    long area;
    String text;

    public Box(int x, int y, int tx, int ty) {
        this.x = x;
        this.y = y;
        this.tx = tx;
        this.ty = ty;
        this.area = Math.multiplyExact((long) (tx - x), (long) (ty - y));
    }

    @Override
    public int compareTo(Box other) {
        int areaCmp = Long.compare(other.area, this.area);
        if (areaCmp != 0) return areaCmp;
        int xCmp = Integer.compare(this.x, other.x);
        if (xCmp != 0) return xCmp;
        return Integer.compare(this.y, other.y);
    }
}

class Point {
    int x, y;

    Point(int x, int y) {
        this.x = x;
        this.y = y;
    }
}

public class ActivityDay {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int N = sc.nextInt();
        int M = sc.nextInt();
        int L = sc.nextInt();

        TreeSet<Integer> xCoordsSet = new TreeSet<>();
        TreeSet<Integer> yCoordsSet = new TreeSet<>();
        xCoordsSet.add(0);
        xCoordsSet.add(N);
        yCoordsSet.add(0);
        yCoordsSet.add(M);

        int[][] lines = new int[L][4];
        for (int i = 0; i < L; i++) {
            lines[i][0] = sc.nextInt();
            lines[i][1] = sc.nextInt();
            lines[i][2] = sc.nextInt();
            lines[i][3] = sc.nextInt();
            xCoordsSet.add(lines[i][0]);
            xCoordsSet.add(lines[i][2]);
            yCoordsSet.add(lines[i][1]);
            yCoordsSet.add(lines[i][3]);
        }
        int R = sc.nextInt();
        sc.nextLine(); 
        String[] strings = sc.nextLine().split(" ");

        List<Integer> xCoords = new ArrayList<>(xCoordsSet);
        List<Integer> yCoords = new ArrayList<>(yCoordsSet);

        Map<Integer, Integer> xMap = new HashMap<>();
        Map<Integer, Integer> yMap = new HashMap<>();
        for (int i = 0; i < xCoords.size(); i++) xMap.put(xCoords.get(i), i);
        for (int i = 0; i < yCoords.size(); i++) yMap.put(yCoords.get(i), i);
        
        int numXCells = xCoords.size() - 1;
        int numYCells = yCoords.size() - 1;
        boolean[][] vertical_barriers = new boolean[numXCells][numYCells];
    boolean[][] horizontal_barriers = new boolean[numXCells][numYCells];
        for (int[] line : lines) {
            int x1 = line[0], y1 = line[1], x2 = line[2], y2 = line[3];
            if (x1 == x2) { // Vertical line
                int xIdx = xMap.get(x1) - 1;
                if (xIdx >= 0) {
                    int yStart = Math.min(y1, y2), yEnd = Math.max(y1, y2);
                    for (int j = 0; j < numYCells; j++) {
                        int cellYStart = yCoords.get(j), cellYEnd = yCoords.get(j + 1);
                        if (cellYEnd > yStart && cellYStart < yEnd) {
                            vertical_barriers[xIdx][j] = true;
                        }
                    }
                }
            } else { // Horizontal line
                int yIdx = yMap.get(y1) - 1;
                if (yIdx >= 0) {
                    int xStart = Math.min(x1, x2), xEnd = Math.max(x1, x2);
                    for (int i2 = 0; i2 < numXCells; i2++) {
                        int cellXStart = xCoords.get(i2), cellXEnd = xCoords.get(i2 + 1);
                        if (cellXEnd > xStart && cellXStart < xEnd) {
                            horizontal_barriers[i2][yIdx] = true;
                        }
                    }
                }
            }
        }

        List<Box> foundBoxes = new ArrayList<>();
        boolean[][] visited = new boolean[numXCells][numYCells];

        for (int j = 0; j < numYCells; j++) {
            for (int i = 0; i < numXCells; i++) {
                if (visited[i][j]) continue;

                List<Point> region = new ArrayList<>();
                Stack<Point> stack = new Stack<>();
                stack.push(new Point(i, j));
                visited[i][j] = true;

                int minI = i, maxI = i, minJ = j, maxJ = j;

                while (!stack.isEmpty()) {
                    Point p = stack.pop();
                    region.add(p);

                    minI = Math.min(minI, p.x);
                    maxI = Math.max(maxI, p.x);
                    minJ = Math.min(minJ, p.y);
                    maxJ = Math.max(maxJ, p.y);

                    // Right
                    if (p.x + 1 < numXCells && !visited[p.x + 1][p.y] && !vertical_barriers[p.x][p.y]) {
                        visited[p.x + 1][p.y] = true;
                        stack.push(new Point(p.x + 1, p.y));
                    }
                    // Left
                    if (p.x - 1 >= 0 && !visited[p.x - 1][p.y] && !vertical_barriers[p.x - 1][p.y]) {
                        visited[p.x - 1][p.y] = true;
                        stack.push(new Point(p.x - 1, p.y));
                    }
                    // Down
                    if (p.y + 1 < numYCells && !visited[p.x][p.y + 1] && !horizontal_barriers[p.x][p.y]) {
                        visited[p.x][p.y + 1] = true;
                        stack.push(new Point(p.x, p.y + 1));
                    }
                    // Up
                    if (p.y - 1 >= 0 && !visited[p.x][p.y - 1] && !horizontal_barriers[p.x][p.y - 1]) {
                        visited[p.x][p.y - 1] = true;
                        stack.push(new Point(p.x, p.y - 1));
                    }
                }

                int bl_x = xCoords.get(minI);
                int bl_y = yCoords.get(minJ);
                int tr_x = xCoords.get(maxI + 1);
                int tr_y = yCoords.get(maxJ + 1);
                foundBoxes.add(new Box(bl_x, bl_y, tr_x, tr_y));
            }
        }

        // Sort by y then x
        foundBoxes.sort(new Comparator<Box>() {
            @Override
            public int compare(Box b1, Box b2) {
                int cmpY = Integer.compare(b1.y, b2.y);
                if (cmpY != 0) return cmpY;
                return Integer.compare(b1.x, b2.x);
            }
        });

        for (int i = 0; i < strings.length && i < foundBoxes.size(); i++) {
            foundBoxes.get(i).text = strings[i];
        }

        Collections.sort(foundBoxes);

    String raghusString = foundBoxes.get(R - 1).text;
    if (raghusString == null) raghusString = "";

        long totalValue = 0;
        for (char c : raghusString.toCharArray()) {
            totalValue += c;
        }

        System.out.println(totalValue);
        sc.close();
    }
}