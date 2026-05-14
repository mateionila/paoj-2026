package com.pao.laboratory07.exercise1;

import com.pao.laboratory07.exercise1.exceptions.CannotCancelFinalOrderException;
import com.pao.laboratory07.exercise1.exceptions.CannotRevertInitialOrderStateException;
import com.pao.laboratory07.exercise1.exceptions.OrderIsAlreadyFinalException;

import java.util.ArrayList;
import java.util.List;

public class Order {
    private OrderState state;
    private List<OrderState> history;

    public Order(OrderState state) {
        this.state = state;
        this.history = new ArrayList<>();
    }

    public void nextState() {
        if (state.isFinal()) {
            throw new OrderIsAlreadyFinalException();
        }
        history.add(state);
        state = state.next();
        System.out.println("Order state updated to: " + state);
    }

    public void cancel() {
        if (state.isFinal()) {
            throw new CannotCancelFinalOrderException();
        }
        history.add(state);
        state = OrderState.CANCELED;
        System.out.println("Order has been canceled.");
    }

    public void undoState() {
        if (history.isEmpty()) {
            throw new CannotRevertInitialOrderStateException();
        }
        state = history.remove(history.size() - 1);
        System.out.println("Order state reverted to: " + state);
    }
}
