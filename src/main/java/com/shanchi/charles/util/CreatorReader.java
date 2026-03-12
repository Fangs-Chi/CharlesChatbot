package com.shanchi.charles.util;

import com.shanchi.charles.annotation.CreatorInfo;

public class CreatorReader {

    public static String getCreatorInfo(Class<?> clazz){

        if(clazz.isAnnotationPresent(CreatorInfo.class)){

            CreatorInfo info = clazz.getAnnotation(CreatorInfo.class);

            return 
                    "\n" + info.name() +
                   "\n" + info.university() +
                   "\n" + info.enrollment();
        }

        return "Creator information not found.";
    }

}