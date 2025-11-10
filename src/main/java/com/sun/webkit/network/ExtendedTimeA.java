/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sun.webkit.network;

/**
 *
 * @author Thinkpad
 */
public class ExtendedTimeA {
    
    final ExtendedTime extendedTime;
    public ExtendedTimeA(ExtendedTime extendedTime) {
        this.extendedTime = extendedTime;
    }
    
    public ExtendedTimeA(long time){
        this.extendedTime = new ExtendedTime(time, 0);
    }

    public static ExtendedTimeA currentTime() {
        return new ExtendedTimeA(ExtendedTime.currentTime());
    }

    public long baseTime() {
        return extendedTime.baseTime();
    }

    public int subtime() {
        return extendedTime.subtime();
    }

    public ExtendedTimeA incrementSubtime() {
        return new ExtendedTimeA(extendedTime.incrementSubtime());
    }

    public int compareTo(ExtendedTimeA otherExtendedTime) {
        return extendedTime.compareTo(otherExtendedTime.extendedTime);
    }

    public String toString() {
        return extendedTime.toString();
    }
    
    public long asLongTimestamp(){
        return baseTime();
    }

    @Override
    public int hashCode() {
        return extendedTime.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        return extendedTime.equals(obj);
    }
    
    
}
