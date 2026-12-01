package org.delcom.ifs25007springbootcashflow.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Consumer;

/** Menjalankan pekerjaan di thread latar dan mengembalikan hasil ke UI lewat polling (tanpa @Push). */
final class AsyncUi {

    private AsyncUi() {
    }

    static <T> void run(Component owner, Callable<T> work, Consumer<T> onSuccess, Consumer<Throwable> onError,
            Component... busyIndicators) {
        UI ui = owner.getUI().orElseGet(UI::getCurrent);
        for (Component indicator : busyIndicators) {
            indicator.setVisible(true);
        }
        int previousPoll = ui.getPollInterval();
        ui.setPollInterval(250);
        CompletableFuture.supplyAsync(() -> {
            try {
                return work.call();
            } catch (Exception e) {
                throw new CompletionException(e);
            }
        }).whenComplete((result, failure) -> ui.access(() -> {
            ui.setPollInterval(previousPoll);
            for (Component indicator : busyIndicators) {
                indicator.setVisible(false);
            }
            if (failure == null) {
                onSuccess.accept(result);
            } else {
                onError.accept(failure instanceof CompletionException && failure.getCause() != null
                        ? failure.getCause()
                        : failure);
            }
        }));
    }
}
