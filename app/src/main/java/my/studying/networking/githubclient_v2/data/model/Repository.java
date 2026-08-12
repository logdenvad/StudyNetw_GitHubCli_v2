package my.studying.networking.githubclient_v2.data.model;

import com.google.gson.annotations.SerializedName;

public class Repository {

    @SerializedName("name")
    private String name;

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("description")
    private String description;

    @SerializedName("fork")
    private boolean fork;

    @SerializedName("forks_count")
    private int forksCount;

    @SerializedName("watchers_count")
    private int watchersCount;

    @SerializedName("open_issues_count")
    private int openIssuesCount;

    @SerializedName("parent")
    private Repository parent;

    public Repository() {
    }

    public Repository(String name, String fullName, String description, boolean fork, int forksCount, int watchersCount, int openIssuesCount, Repository parent) {
        this.name = name;
        this.fullName = fullName;
        this.description = description;
        this.fork = fork;
        this.forksCount = forksCount;
        this.watchersCount = watchersCount;
        this.openIssuesCount = openIssuesCount;
        this.parent = parent;
    }

    public String getName() {
        return name;
    }

    public String getFullName() {
        return fullName;
    }

    public String getDescription() {
        return description;
    }

    public boolean isFork() {
        return fork;
    }

    public boolean getFork() {
        return fork;
    }

    public int getForksCount() {
        return forksCount;
    }

    public int getWatchersCount() {
        return watchersCount;
    }

    public int getOpenIssuesCount() {
        return openIssuesCount;
    }

    public Repository getParent() {
        return parent;
    }
}
