package my.studying.networking.githubclient_v2.data.repository;

public interface RepoCallback<T> {
    void onSuccess(T result);
    void onError(Throwable throwable);
}
