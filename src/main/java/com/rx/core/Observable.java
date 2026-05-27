package com.rx.core;

import com.rx.disposable.Disposable;
import com.rx.disposable.SimpleDisposable;
import com.rx.schedulers.Scheduler;

import java.util.function.Function;
import java.util.function.Predicate;

public class Observable<T> {

    public interface OnSubscribe<T> {
        void subscribe(Observer<T> observer, Disposable disposable);
    }

    private final OnSubscribe<T> source;

    private Scheduler subscribeScheduler;
    private Scheduler observeScheduler;

    private Observable(OnSubscribe<T> source) {
        this.source = source;
    }

    public static <T> Observable<T> create(OnSubscribe<T> source) {
        return new Observable<>(source);
    }

    public Disposable subscribe(Observer<T> observer) {

        SimpleDisposable disposable = new SimpleDisposable();

        Runnable task = () -> {

            try {

                source.subscribe(
                        new Observer<T>() {

                            @Override
                            public void onNext(T item) {

                                if (disposable.isDisposed()) {
                                    return;
                                }

                                Runnable emitTask =
                                        () -> observer.onNext(item);

                                if (observeScheduler != null) {
                                    observeScheduler.execute(emitTask);
                                } else {
                                    emitTask.run();
                                }
                            }

                            @Override
                            public void onError(Throwable t) {

                                Runnable errorTask =
                                        () -> observer.onError(t);

                                if (observeScheduler != null) {
                                    observeScheduler.execute(errorTask);
                                } else {
                                    errorTask.run();
                                }
                            }

                            @Override
                            public void onComplete() {

                                Runnable completeTask =
                                        observer::onComplete;

                                if (observeScheduler != null) {
                                    observeScheduler.execute(completeTask);
                                } else {
                                    completeTask.run();
                                }
                            }
                        },
                        disposable
                );

            } catch (Exception e) {
                observer.onError(e);
            }

        };

        if (subscribeScheduler != null) {
            subscribeScheduler.execute(task);
        } else {
            task.run();
        }

        return disposable;
    }

    public <R> Observable<R> map(Function<T, R> mapper) {

        return create((observer, disposable) ->
                subscribe(new Observer<T>() {

                    @Override
                    public void onNext(T item) {

                        try {
                            observer.onNext(mapper.apply(item));
                        } catch (Exception e) {
                            observer.onError(e);
                        }
                    }

                    @Override
                    public void onError(Throwable t) {
                        observer.onError(t);
                    }

                    @Override
                    public void onComplete() {
                        observer.onComplete();
                    }
                }));
    }

    public Observable<T> filter(Predicate<T> predicate) {

        return create((observer, disposable) ->
                subscribe(new Observer<T>() {

                    @Override
                    public void onNext(T item) {

                        try {

                            if (predicate.test(item)) {
                                observer.onNext(item);
                            }

                        } catch (Exception e) {
                            observer.onError(e);
                        }
                    }

                    @Override
                    public void onError(Throwable t) {
                        observer.onError(t);
                    }

                    @Override
                    public void onComplete() {
                        observer.onComplete();
                    }
                }));
    }

    public <R> Observable<R> flatMap(
            Function<T, Observable<R>> mapper
    ) {

        return create((observer, disposable) ->
                subscribe(new Observer<T>() {

                    @Override
                    public void onNext(T item) {

                        try {

                            mapper.apply(item)
                                    .subscribe(new Observer<R>() {

                                        @Override
                                        public void onNext(R item) {
                                            observer.onNext(item);
                                        }

                                        @Override
                                        public void onError(Throwable t) {
                                            observer.onError(t);
                                        }

                                        @Override
                                        public void onComplete() {

                                        }
                                    });

                        } catch (Exception e) {
                            observer.onError(e);
                        }
                    }

                    @Override
                    public void onError(Throwable t) {
                        observer.onError(t);
                    }

                    @Override
                    public void onComplete() {
                        observer.onComplete();
                    }
                }));
    }

    public Observable<T> subscribeOn(Scheduler scheduler) {
        this.subscribeScheduler = scheduler;
        return this;
    }

    public Observable<T> observeOn(Scheduler scheduler) {
        this.observeScheduler = scheduler;
        return this;
    }
}
