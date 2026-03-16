# Java File Organizer

A Java automation tool that automatically organizes files into categorized folders.

## Features

- Automatically detects new files in a directory
- Categorizes files based on extension
- Moves files into folders like images, videos, documents
- Renames files with timestamps to avoid duplicates
- Uses Java WatchService for real-time monitoring
- Uses ExecutorService for concurrent processing

## How It Works

1. Scans existing files in the directory
2. Watches the folder for new files
3. Moves files into categorized folders

## Run the Program

Compile:

javac FileOrganizer.java

Run:

java FileOrganizer

## Example
## here i take the tests folder you can change according to your uses
tests/

photo.jpg  
movie.mp4  

SortedFiles/

images/  
videos/  

## Future Improvements

- Ignore incomplete downloads
- CLI arguments for source/target
- Logging system
- Docker support