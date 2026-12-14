package yt.ren.slate.event;

@FunctionalInterface
public interface EventListener<E extends Event> {
    void handle(E event);
}
