package com.rx;

import com.rx.core.Observable;
import com.rx.core.Observer;
import com.rx.schedulers.ComputationScheduler;
import com.rx.schedulers.IOThreadScheduler;

public class Demo {

    public static void main(String[] args) {

        Observable<Integer> observable =
                Observable.create((observer, disposable) -> {

                    for (int i = 1; i <= 5; i++) {

                        observer.onNext(i);

                        try {
                            Thread.sleep(500);
                        } catch (InterruptedException e) {
                            observer.onError(e);
                        }
                    }

                    observer.onComplete();
                });

        observable
                .map(x -> x * 10)
                .filter(x -> x >= 20)
                .subscribeOn(new IOThreadScheduler())
                .observeOn(new ComputationScheduler())
                .subscribe(new Observer<Integer>() {

                    @Override
                    public void onNext(Integer item) {

                        System.out.println(
                                "Received: "
                                        + item
                                        + " | Thread: "
                                        + Thread.currentThread().getName()
                        );
                    }

                    @Override
                    public void onError(Throwable t) {
                        System.out.println("Error: " + t.getMessage());
                    }

                    @Override
                    public void onComplete() {
                        System.out.println("Stream completed");
                    }
                });

        try {
            Thread.sleep(4000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
