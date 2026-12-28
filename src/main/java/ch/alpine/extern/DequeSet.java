// code by jph
package ch.alpine.extern;

import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.Set;

public final class DequeSet<T> implements Serializable {
  private final LinkedHashSet<T> set;
  private final Deque<T> deque;

  public DequeSet(Collection<T> collection) {
    set = new LinkedHashSet<>(collection);
    deque = new ArrayDeque<>(set);
  }

  public boolean isEmpty() {
    return deque.isEmpty();
  }

  public T poll() {
    return deque.poll();
  }

  public Set<T> set() {
    return Collections.unmodifiableSet(set);
  }

  public void digest(T next) {
    if (set.add(next))
      deque.add(next);
  }
}
