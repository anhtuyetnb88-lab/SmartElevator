package com.smartelevator.core;

import java.util.*;

public class ElevatorRecord {
    public enum Facing { NORTH, SOUTH, EAST, WEST }

    public static final int MIN_SIZE = 2;
    public static final int MAX_SIZE = 4;
    public static final int MAX_FLOORS = 80;
    public static final int MIN_FLOOR_GAP = 4; // 3 block chiều cao cửa + 1 block trung gian

    public String id;
    public int originX, originY, originZ;
    public int width;
    public int depth;
    public Facing facing;
    public double speed = 0.25;
    public int currentFloorIndex = 0;
    public List<FloorEntry> floors = new ArrayList<>();

    public static class FloorEntry {
        public int y;
        public String name;
        public FloorEntry(int y, String name) {
            this.y = y;
            this.name = name;
        }
    }

    public boolean isValidSize(int w, int d) {
        return w >= MIN_SIZE && w <= MAX_SIZE && d >= MIN_SIZE && d <= MAX_SIZE;
    }

    public boolean canAddFloorY(int newY) {
        if (floors.size() >= MAX_FLOORS) return false;
        for (FloorEntry f : floors) {
            if (Math.abs(newY - f.y) < MIN_FLOOR_GAP) return false;
        }
        return true;
    }

    public int addFloor(int newY, String customName) {
        if (!canAddFloorY(newY)) return -1;
        FloorEntry cur = floors.isEmpty() ? null : floors.get(
                Math.max(0, Math.min(currentFloorIndex, floors.size() - 1)));
        String label = (customName == null || customName.isBlank())
                ? String.valueOf(floors.size() + 1) : customName;
        FloorEntry added = new FloorEntry(newY, label);
        floors.add(added);
        floors.sort(Comparator.comparingInt(a -> a.y));
        if (cur != null) currentFloorIndex = Math.max(0, floors.indexOf(cur));
        return floors.indexOf(added);
    }

    /** Dùng cho Elevator Modifier: sửa tọa độ Y nhưng vẫn giữ ràng buộc ΔY >= 4 */
    public boolean updateFloorY(int index, int newY) {
        if (index < 0 || index >= floors.size()) return false;
        for (int i = 0; i < floors.size(); i++) {
            if (i != index && Math.abs(newY - floors.get(i).y) < MIN_FLOOR_GAP) return false;
        }
        FloorEntry cur = floors.get(Math.max(0, Math.min(currentFloorIndex, floors.size() - 1)));
        floors.get(index).y = newY;
        floors.sort(Comparator.comparingInt(a -> a.y));
        currentFloorIndex = Math.max(0, floors.indexOf(cur));
        return true;
    }

    /** Trả về tọa độ {x, y, z} của Landing Door thẳng hàng phía trước buồng */
    public int[] getDoorCoords(int floorY) {
        int doorX = originX + (width / 2);
        int doorZ = originZ + (depth / 2);
        return switch (facing) {
            case NORTH -> new int[]{doorX, floorY, originZ - 1};
            case SOUTH -> new int[]{doorX, floorY, originZ + depth};
            case WEST  -> new int[]{originX - 1, floorY, doorZ};
            case EAST  -> new int[]{originX + width, floorY, doorZ};
        };
    }

    /** Hiển thị mũi tên nút gọi thang: tầng đầu -> ^, tầng cuối -> v, tầng giữa -> ^ / v */
    public String getCallArrows(int y) {
        if (floors.size() <= 1) return "";
        if (floors.get(0).y == y) return "^";
        if (floors.get(floors.size() - 1).y == y) return "v";
        return "^ / v";
    }
}
