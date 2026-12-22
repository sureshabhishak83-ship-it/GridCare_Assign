import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

// FIFO. Keeping both ends means neither operation needs a traversal.
public final class LinkedQueue<T> {

    private static final class Node<T> {
        final T item;
        Node<T> next;

        Node(T item) {
            this.item = item;
        }
    }

    private Node<T> front;
    private Node<T> rear;
    private int size;

    public void enqueue(T item) {
        Node<T> node = new Node<>(Objects.requireNonNull(item));

        if (isEmpty()) {
            front = node;
        } else {
            rear.next = node;
        }

        rear = node;
        size++;
    }

    public T peek() {
        if (isEmpty()) {
            throw new NoSuchElementException(
                    "The intake queue is empty.");
        }

        return front.item;
    }

    public T dequeue() {
        T item = peek();

        front = front.next;
        size--;

        if (front == null) {
            rear = null;
        }
        return item;
    }

    public boolean isEmpty() {
        return front == null;
    }

    public int size() {
        return size;
    }

    public List<T> snapshot() {
        List<T> items = new ArrayList<>();

        for (Node<T> node = front; node != null; node = node.next) {
            items.add(node.item);
        }
        return items;
    }
}
