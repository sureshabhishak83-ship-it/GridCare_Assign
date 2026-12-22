import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

// A negative comparison means the first item should come out earlier.
public final class MinHeap<T> {

    private final List<T> items = new ArrayList<>();
    private final Comparator<T> order;

    public MinHeap(Comparator<T> order) {
        this.order = Objects.requireNonNull(order, "Comparator is required.");
    }

    public void offer(T item) {
        items.add(Objects.requireNonNull(item));

        int child = items.size() - 1;

        while (child > 0) {
            int parent = (child - 1) / 2;

            if (order.compare(items.get(child), items.get(parent)) >= 0) {
                break;
            }

            Collections.swap(items, child, parent);
            child = parent;
        }
    }

    public T peek() {
        if (isEmpty()) {
            throw new NoSuchElementException(
                    "The priority queue is empty.");
        }

        return items.get(0);
    }

    public T poll() {
        T first = peek();
        T last = items.remove(items.size() - 1);

        if (!isEmpty()) {
            items.set(0, last);
            siftDown(0);
        }
        return first;
    }

    private void siftDown(int parent) {
        while (parent < items.size() / 2) {
            int left = 2 * parent + 1;
            int right = left + 1;
            int best = left;

            if (right < items.size()
                    && order.compare(items.get(right), items.get(left)) < 0) {
                best = right;
            }

            if (order.compare(items.get(parent), items.get(best)) <= 0) {
                break;
            }

            Collections.swap(items, parent, best);
            parent = best;
        }
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int size() {
        return items.size();
    }

    // The backing array is only partially ordered. Drain a copy for a sorted view.
    public List<T> sortedCopy() {
        MinHeap<T> copy = new MinHeap<>(order);
        copy.items.addAll(items);

        List<T> sorted = new ArrayList<>();

        while (!copy.isEmpty()) {
            sorted.add(copy.poll());
        }
        return sorted;
    }
}

