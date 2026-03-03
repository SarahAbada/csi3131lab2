/*--------------------------------------------------------------------------
File: mon2.c

Description: This program creates a process to run the program identified
             on the commande line.  It will then start procmon in another
	     process to monitor the change in the state of the first process.
	     After 20 seconds, signals are sent to the processes to terminate
	     them.

	     Also a third process is created to run the program filter.  
	     A pipe is created between the procmon process and the filter
	     process so that the standard output from procmon is sent to
	     the standard input of the filter process.
--------------------------------------------------------------------------*/
#include <stdio.h>
#include <stdlib.h>
#include <sys/types.h>
#include <signal.h>
#include <unistd.h>   // fork, execl, pipe, dup2, close, sleep, STDIN_FILENO, STDOUT_FILENO


/* It's all done in main */
int main(int argc, char **argv)
{
    char    *program;

    if (argc != 2) {
        printf("Usage: mon2 fileName\n where fileName is an executable file.\n");
        exit(-1);
    } else
        program = argv[1];  /* This is the program to run and monitor */


    /* First Step: Create the first process to run the program from the command line */
    pid_t pid = fork();
    if (pid == 0) {
        /* This is the child process - run the program */
        execl(program, program, NULL);
        /* If we get here, there was an error */
        perror("execl failed");
        exit(-1);
    } else if (pid < 0) {
        /* Fork failed */
        perror("fork failed");
        exit(-1);
    }
    /* Second step: Create the pipe to be used for connecting procmon to filter */
    int fd[2];
    pipe(fd);
    /* Third step: Lets create the filter process - don't forget to connect to the pipe */
    pid_t pid_filter = fork();

    if (pid_filter == 0) {
        /* This is the child process - run the program */
        dup2(fd[0], STDIN_FILENO);  /* Redirect stdin to read from pipe */
        close(fd[0]);  /* Close the read end of the pipe */
        close(fd[1]);  /* Close the write end of the pipe */
        execl("./filter", "filter", NULL);
        /* If we get here, there was an error */
        perror("execl failed");
        exit(-1);
    } else if (pid_filter < 0) {
        /* Fork failed */
        perror("fork failed");
        exit(-1);
    }
    /* Fourth step: Lets create the procmon process - don't forget to connect to the pipe */
    pid_t pid_procmon = fork();

    if (pid_procmon == 0) {
        /* This is the child process - run the program */
        dup2(fd[1], STDOUT_FILENO);  /* Redirect stdout to write to pipe */
        close(fd[0]);  /* Close the read end of the pipe */
        close(fd[1]);  /* Close the write end of the pipe */
        char pid_arg[32];
        snprintf(pid_arg, sizeof(pid_arg), "%d", pid);
        execl("./procmon", "procmon", pid_arg, NULL);
        /* If we get here, there was an error */
        perror("execl failed");
        exit(-1);
    } else if (pid_procmon < 0) {
        /* Fork failed */
        perror("fork failed");
        exit(-1);
    }
    close(fd[0]);  /* Close the read end of the pipe in the parent */
    close(fd[1]);  /* Close the write end of the pipe in the parent */
    /* Fifth step: Let things run for 20 seconds */
    sleep(20);

    /* Last step: 
       1. Kill the process running the program
       2. Sleep for 2 seconds 
       3. Kill the procmon and filter processes
    */
    kill(pid, SIGTERM);
    sleep(2);
    kill(pid_procmon, SIGTERM);
    kill(pid_filter, SIGTERM);

    return(0);  /* All done */
}



