package be.uantwerpen.sd.project;

import java.util.List;

public final class ListUtils {

    private ListUtils() {}

    public static <T> String removeItem(List<T> list, T item, String type) {
        if (item == null) {
            return type + " cannot be null";
        }
        if (list.remove(item)) {
            return "Removed " + type + " " + item;
        }
        return type + " " + item + " not found";
    }
    public static <T> String addItem(List<T> list, T item, String type, boolean noduplicate) {
        if (item == null){
            return type + " cannot be null";
        }
        if (list.contains(item) && noduplicate) {
            return "This " + type + " has already been added";
        }
        list.add(item);
        return type + " has been added";
    }
}

