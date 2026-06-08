package com.abel.aov.skill;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class DelayedTaskQueue {

    private record DelayedTask(int ticksRemaining, Runnable task) {}

    private static final List<DelayedTask> queue = new ArrayList<>();
    private static final List<DelayedTask> toAdd = new ArrayList<>();

    public static void schedule(int delayTicks, Runnable task) {
        toAdd.add(new DelayedTask(delayTicks, task));
    }

    public static void tick() {
        // Thêm task mới vào queue trước
        queue.addAll(toAdd);
        toAdd.clear();

        List<DelayedTask> nextQueue = new ArrayList<>();

        for (DelayedTask entry : queue) {
            int remaining = entry.ticksRemaining() - 1;
            if (remaining <= 0) {
                entry.task().run();
                // Không thêm lại — task đã xong
            } else {
                nextQueue.add(new DelayedTask(remaining, entry.task()));
            }
        }

        queue.clear();
        queue.addAll(nextQueue);
    }
}