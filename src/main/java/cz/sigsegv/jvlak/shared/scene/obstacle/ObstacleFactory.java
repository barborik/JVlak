package cz.sigsegv.jvlak.shared.scene.obstacle;

public class ObstacleFactory {
    /**
     * Create Obstacle instance from an ObstacleType.
     *
     * @param type
     * @return Created Obstacle instance
     */
    public static Obstacle createObstacle(ObstacleType type) {
        switch (type) {
            case WALL:
                return new Obstacle("OBSTACLE_WALL", type);
        }

        return null;
    }

    private ObstacleFactory() {
    }
}
