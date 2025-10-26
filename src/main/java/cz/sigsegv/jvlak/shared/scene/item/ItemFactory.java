package cz.sigsegv.jvlak.shared.scene.item;

public class ItemFactory {
    /**
     * Create Item instance from an ItemType.
     *
     * @param type
     * @return Created Item instance
     */
    public static Item createItem(ItemType type) {
        if (type == null) {
            return null;
        }

        switch (type) {
            case COIN:
                return new Item("ITEM_COIN", type, 10);
            case DUKE:
                return new Item("ITEM_DUKE", type, 20);
            case TACO:
                return new Item("ITEM_TACO", type, 30);
            case WOOD:
                return new Item("ITEM_WOOD", type, 40);
            case GOLD:
                return new Item("ITEM_GOLD", type, 50);
            case RUBY:
                return new Item("ITEM_RUBY", type, 60);
            case JAVA:
                return new Item("ITEM_JAVA", type, 70);
            default:
                return null;
        }
    }

    private ItemFactory() {
    }
}
