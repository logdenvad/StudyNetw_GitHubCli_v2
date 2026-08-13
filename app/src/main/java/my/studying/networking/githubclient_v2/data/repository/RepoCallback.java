package my.studying.networking.githubclient_v2.data.repository;

public interface RepoCallback<T> {
    void onSuccess(T data);
    void onError(String message);
}
