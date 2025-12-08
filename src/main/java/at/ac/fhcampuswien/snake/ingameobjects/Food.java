package at.ac.fhcampuswien.snake.ingameobjects;

import at.ac.fhcampuswien.snake.util.Constants;
import at.ac.fhcampuswien.snake.util.StateManager;

import java.util.Objects;
import java.util.Random;

public class Food {

    private final Position position;

    private String foodType;

    private boolean isSpecialFood;

    public int getScoreValue() {
        return scoreValue;
    }

    private int scoreValue;
    Random random = new Random();

    private static final int REGULAR_SCORE_VALUE = 1;
    private static final int SPECIAL_SCORE_VALUE = 3;

    private int specialFoodTimeToLive;

    private static final String[] REGULAR_FOOD_TYPES = new String[]{"1.png", "2.png", "3.png",
            "4.png", "5.png", "6.png", "7.png", "8.png", "9.png", "10.png",
            "11.png", "12.png", "13.png", "14.png", "15.png"};

    private static final String[] SPECIAL_FOOD_TYPES = new String[]{"B1.png", "B2.png",
            "B3.png", "B4.png", "B5.png", "B6.png"};


    /**
     * This Constructor creates a new food Element.
     * It checks for collisions with the SNAKE Object.
     * By random there will also be a FoodType assigned.
     */
    public Food(Snake snake, Wall wall, Food currentlyExistingRegularFood,
                boolean isSpecialFood, String previousFoodType) {
        int scoreValueMultiplierBasedOnDifficulty =
                getScoreValueMultiplier(StateManager.getDifficulty());
        initFoodTypeAndScore(isSpecialFood, previousFoodType, scoreValueMultiplierBasedOnDifficulty);
        this.position = findValidFoodPosition(
                snake, wall, isSpecialFood, currentlyExistingRegularFood
        );
    }

    private int getScoreValueMultiplier(Constants.Difficulty difficulty) {
        switch (difficulty) {
            case EASY -> { return 1; }
            case MEDIUM -> { return 2; }
            case HARD -> { return 3; }
            default -> throw new IllegalStateException("Unexpected value: " + difficulty);
        }
    }

    private void initFoodTypeAndScore(boolean isSpecialFood,
                                      String previousFoodType,
                                      int scoreValueMultiplierBasedOnDifficulty) {
        if (isSpecialFood) {
            this.isSpecialFood = true;
            this.scoreValue = SPECIAL_SCORE_VALUE * scoreValueMultiplierBasedOnDifficulty;
            this.specialFoodTimeToLive = random.nextInt(18, 36);
            do {
                int foodTypeNumber = random.nextInt(0, SPECIAL_FOOD_TYPES.length);
                this.foodType = SPECIAL_FOOD_TYPES[foodTypeNumber];
            } while (Objects.equals(foodType, previousFoodType));
        } else {
            this.isSpecialFood = false;
            this.scoreValue = REGULAR_SCORE_VALUE * scoreValueMultiplierBasedOnDifficulty;
            this.specialFoodTimeToLive = -1;
            do {
                int foodTypeNumber = random.nextInt(0, REGULAR_FOOD_TYPES.length);
                foodType = REGULAR_FOOD_TYPES[foodTypeNumber];
            } while (Objects.equals(foodType, previousFoodType));
        }
    }

    private Position findValidFoodPosition(Snake snake,
                                           Wall wall,
                                           boolean isSpecialFood,
                                           Food currentlyExistingRegularFood) {
        boolean isTargetFieldFree;
        int foodXCoord;
        int foodYCoord;
        int segmentNumberX = Constants.NUMBER_OF_ROWS_AND_COLS - 2;
        int segmentNumberY = Constants.NUMBER_OF_ROWS_AND_COLS - 3;
        do {
            isTargetFieldFree = true;
            foodXCoord = random.nextInt(1, segmentNumberX);
            foodYCoord = random.nextInt(1, segmentNumberY);
            foodXCoord *= Constants.OBJECT_SIZE_MEDIUM;
            foodYCoord *= Constants.OBJECT_SIZE_MEDIUM;
            if (!isPositionFreeOfSnake(foodXCoord, foodYCoord, snake)) {
                isTargetFieldFree = false;
            }
            if (isTargetFieldFree && wall != null &&
                    !isPositionFreeOfWall(foodXCoord, foodYCoord, wall)) {
                isTargetFieldFree = false;
            }
            if (isTargetFieldFree && isSpecialFood &&
                    currentlyExistingRegularFood != null &&
                    !isPositionDifferentFromRegularFood(foodXCoord, foodYCoord, currentlyExistingRegularFood)) {
                isTargetFieldFree = false;
            }
        } while (!isTargetFieldFree);
        return new Position(foodXCoord, foodYCoord);
    }

    private boolean isPositionFreeOfSnake(int x, int y, Snake snake) {
        boolean isFree = true;
        int i = 0;
        do {
            if (snake.getSegments().get(i).getX() == x &&
                    snake.getSegments().get(i).getY() == y) {
                isFree = false;
            }
            i++;
        } while (isFree && i < snake.getSegments().size());
        return isFree;
    }

    private boolean isPositionFreeOfWall(int x, int y, Wall wall) {
        boolean isFree = true;
        int j = 0;
        do {
            if (wall.getSegments().get(j).getX() == x &&
                    wall.getSegments().get(j).getY() == y) {
                isFree = false;
            }
            j++;
        } while (isFree && j < wall.getSegments().size());
        return isFree;
    }

    private boolean isPositionDifferentFromRegularFood(int x, int y, Food regularFood) {
        return !(regularFood.position.getX() == x &&
                regularFood.position.getY() == y);
    }

    public Position getLocation() {
        return position;
    }

    public String getFoodType() {
        return foodType;
    }

    public boolean isSpecialFood() {
        return isSpecialFood;
    }

    public int getSpecialFoodTimeToLive() {
        return specialFoodTimeToLive;
    }

    public void decreaseSpecialFoodTimeToLive() {
        specialFoodTimeToLive--;
    }
}
