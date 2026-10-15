package com.yes.imservice.context;

public class UserContext {
    private static final ThreadLocal<Long>  threadLocal = new ThreadLocal<>();
    public static void setUserId(Long userId){threadLocal.set(userId);}
    public static Long getId(){return threadLocal.get();}
    public static void remove(){threadLocal.remove();}
}
