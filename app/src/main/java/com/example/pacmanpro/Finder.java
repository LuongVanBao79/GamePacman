package com.example.pacmanpro;

import java.util.ArrayList;

public class Finder {
    private boolean[][] map;
    private Map level;

    // Tái sử dụng để tránh allocation
    private boolean[][] valid;
    private ArrayList<Node> pathList;
    private static final int MAX_NODES = 868; // 31*28

    public Finder(Map pb) {
        level = pb;
        map = new boolean[31][28]; // [y][x]
        valid = new boolean[31][28];
        pathList = new ArrayList<>(MAX_NODES);

        // FIX: mapGame là [y][x], nên loop y trước, x sau
        for(int y = 0; y < 31; y++) {
            for(int x = 0; x < 28; x++) {
                if(pb.mapGame[y][x] != 1) {
                    map[y][x] = false;
                } else {
                    map[y][x] = true;
                }
            }
        }
    }

    public int getMove(int a, int b, int x, int y) {
        // a, b = vị trí hiện tại (x, y trong grid)
        // x, y = vị trí đích (x, y trong grid)

        if(x == a && y == b) {
            return 4;
        }
        if (level.checkBorder(a, b)) {
            return 0;
        }

        // Reset valid array - map[y][x]
        for(int i = 0; i < 31; i++) {
            for(int j = 0; j < 28; j++) {
                valid[i][j] = map[i][j];
            }
        }
        valid[b][a] = true; // b=y, a=x

        // Clear và tái sử dụng ArrayList
        pathList.clear();

        Node start = new Node(a, b, -1); // x, y
        pathList.add(start);

        int done = -1;
        int size = pathList.size();

        for(int i = 0; i < size; i++) {
            Node current = pathList.get(i);

            if(current.x == x && current.y == y) {
                done = i;
                break;
            }

            // Left (x-1)
            if(current.x > 0 && !valid[current.y][current.x - 1]) {
                valid[current.y][current.x - 1] = true;
                pathList.add(new Node(current.x - 1, current.y, i));
            }
            // Up (y-1)
            if(current.y > 0 && !valid[current.y - 1][current.x]) {
                valid[current.y - 1][current.x] = true;
                pathList.add(new Node(current.x, current.y - 1, i));
            }
            // Right (x+1)
            if(current.x < 27 && !valid[current.y][current.x + 1]) {
                valid[current.y][current.x + 1] = true;
                pathList.add(new Node(current.x + 1, current.y, i));
            }
            // Down (y+1)
            if(current.y < 30 && !valid[current.y + 1][current.x]) {
                valid[current.y + 1][current.x] = true;
                pathList.add(new Node(current.x, current.y + 1, i));
            }

            size = pathList.size();

            // Safety check để tránh vòng lặp vô hạn
            if(size > MAX_NODES) {
                return 4;
            }
        }

        if(done == -1) {
            return 4;
        }

        int xp = -1;
        int yp = -1;

        // Backtrack về bước đầu tiên
        while(pathList.get(done).parent != 0) {
            done = pathList.get(done).parent;
        }

        xp = pathList.get(done).x;
        yp = pathList.get(done).y;

        // Trả về hướng di chuyển
        if(xp == a - 1 && yp == b) return 3; // Left
        if(xp == a + 1 && yp == b) return 1; // Right
        if(xp == a && yp == b - 1) return 0; // Up
        if(xp == a && yp == b + 1) return 2; // Down

        return 4;
    }

    private static class Node {
        public int x, y, parent;

        public Node(int a, int b, int c) {
            x = a;
            y = b;
            parent = c;
        }
    }
}