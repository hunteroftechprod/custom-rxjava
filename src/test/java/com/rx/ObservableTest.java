package com.rx;

import com.rx.core.Observable;
import com.rx.core.Observer;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ObservableTest {

    @Test
    void testMapOperator() {

        List<Integer> results = new ArrayList<>();

        Observable<Integer> observable =
                Observable.create((observer, disposable) -> {

                    observer.onNext(1);
                    observer.onNext(2);
                    observer.onComplete();
                });

        observable
                .map(x -> x * 10)
                .subscribe(new Observer<Integer>() {

                    @Override
                    public void onNext(Integer item) {
                        results.add(item);
                    }

                    @Override
                    public void onError(Throwable t) {

                    }

                    @Override
                    public void onComplete() {

                    }
                });

        assertEquals(List.of(10, 20), results);
    }

    @Test
    void testFilterOperator() {

        List<Integer> results = new ArrayList<>();

        Observable<Integer> observable =
                Observable.create((observer, disposable) -> {

                    observer.onNext(1);
                    observer.onNext(2);
                    observer.onNext(3);
                    observer.onComplete();
                });

        observable
                .filter(x -> x % 2 == 1)
                .subscribe(new Observer<Integer>() {

                    @Override
                    public void onNext(Integer item) {
                        results.add(item);
                    }

                    @Override
                    public void onError(Throwable t) {

                    }

                    @Override
                    public void onComplete() {

                    }
                });

        assertEquals(List.of(1, 3), results);
    }

    @Test
    void testFlatMapOperator() {

        List<Integer> results = new ArrayList<>();

        Observable<Integer> observable =
                Observable.create((observer, disposable) -> {

                    observer.onNext(1);
                    observer.onNext(2);
                    observer.onComplete();
                });

        observable
                .flatMap(x ->
                        Observable.<Integer>create((observer, disposable) -> {

                            observer.onNext(x * 100);
                            observer.onComplete();
                        })
                )
                .subscribe(new Observer<Integer>() {

                    @Override
                    public void onNext(Integer item) {
                        results.add(item);
                    }

                    @Override
                    public void onError(Throwable t) {

                    }

                    @Override
                    public void onComplete() {

                    }
                });

        assertEquals(List.of(100, 200), results);
    }
}
